
package com.renewwise.controller;

import com.renewwise.model.Document;
import com.renewwise.model.User;
import com.renewwise.repository.DocumentRepository;
import com.renewwise.repository.UserRepository;
import com.renewwise.repository.ReminderLogRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DocumentController {

    private static final Path UPLOAD_DIR =
            Paths.get("uploads").toAbsolutePath().normalize();

    private static final long MAX_FILE_SIZE = 10L * 1024 * 1024;

    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final ReminderLogRepository reminderLogRepository;

    public DocumentController(
            DocumentRepository documentRepository,
            UserRepository userRepository,
            ReminderLogRepository reminderLogRepository) {

        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.reminderLogRepository = reminderLogRepository;
    }

    private User getLoggedInUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException(
                        "Logged-in user not found"));
    }

    @GetMapping("/")
    public String home(Model model, Authentication authentication) {

        User user = getLoggedInUser(authentication);

        List<Document> documents =
                documentRepository.findAllByUserId(user.getId());

        long validCount = documents.stream()
                .filter(d -> "Valid".equals(d.getStatus()))
                .count();

        long expiringSoonCount = documents.stream()
                .filter(d -> "Expiring Soon".equals(d.getStatus()))
                .count();

        long expiredCount = documents.stream()
                .filter(d -> "Expired".equals(d.getStatus()))
                .count();

        model.addAttribute("documents", documents);
        model.addAttribute("document", new Document());
        model.addAttribute("totalDocuments", documents.size());
        model.addAttribute("validCount", validCount);
        model.addAttribute("expiringSoonCount", expiringSoonCount);
        model.addAttribute("expiredCount", expiredCount);
        model.addAttribute("loggedInUser", user);

        return "index";
    }

    @PostMapping("/add")
    public String addDocument(
            @ModelAttribute Document document,
            @RequestParam(value = "documentFile", required = false)
            MultipartFile file,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(authentication);

        if (document.getDocumentName() == null
                || document.getDocumentName().isBlank()
                || document.getDocumentType() == null
                || document.getDocumentType().isBlank()) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please enter the document name and type.");

            return "redirect:/";
        }

        if (document.getIssueDate() == null
                || document.getExpiryDate() == null) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Please enter both issue date and expiry date.");

            return "redirect:/";
        }

        if (!document.getExpiryDate().isAfter(document.getIssueDate())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "Expiry date must be later than the issue date.");

            return "redirect:/";
        }

        if (file != null && !file.isEmpty()) {

            if (file.getSize() > MAX_FILE_SIZE) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "File is too large. Maximum allowed size is 10 MB.");

                return "redirect:/";
            }

            String originalName = file.getOriginalFilename();
            String extension = getAllowedExtension(originalName);

            if (extension == null) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Only PDF, JPG, JPEG and PNG files are allowed.");

                return "redirect:/";
            }

            String storedName = UUID.randomUUID() + extension;

            try {
                Files.createDirectories(UPLOAD_DIR);

                Path destination =
                        UPLOAD_DIR.resolve(storedName).normalize();

                if (!destination.startsWith(UPLOAD_DIR)) {
                    redirectAttributes.addFlashAttribute(
                            "errorMessage",
                            "Invalid file name.");

                    return "redirect:/";
                }

                Files.copy(
                        file.getInputStream(),
                        destination,
                        StandardCopyOption.REPLACE_EXISTING);

                document.setStoredFileName(storedName);

                document.setOriginalFileName(
                        originalName == null
                                ? storedName
                                : Paths.get(originalName)
                                        .getFileName().toString());

            } catch (IOException ex) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage",
                        "Could not upload the file. Please try again.");

                return "redirect:/";
            }
        }

        document.setUser(user);

        documentRepository.save(document);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Document added successfully!");

        return "redirect:/";
    }

    @GetMapping("/file/{id}")
    public ResponseEntity<Resource> viewFile(
            @PathVariable Long id,
            Authentication authentication) throws IOException {

        User user = getLoggedInUser(authentication);

        Document document = documentRepository
                .findByIdAndUserId(id, user.getId())
                .orElse(null);

        if (document == null
                || document.getStoredFileName() == null
                || document.getStoredFileName().isBlank()) {

            return ResponseEntity.notFound().build();
        }

        Path filePath = UPLOAD_DIR
                .resolve(document.getStoredFileName())
                .normalize();

        if (!filePath.startsWith(UPLOAD_DIR)
                || !Files.exists(filePath)) {

            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(filePath.toUri());

        String contentType = Files.probeContentType(filePath);

        MediaType mediaType = contentType == null
                ? MediaType.APPLICATION_OCTET_STREAM
                : MediaType.parseMediaType(contentType);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\""
                                + safeHeaderName(
                                        document.getOriginalFileName())
                                + "\"")
                .body(resource);
    }

    @GetMapping("/delete/{id}")
    @Transactional
    public String deleteDocument(
            @PathVariable Long id,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        User user = getLoggedInUser(authentication);

        documentRepository
                .findByIdAndUserId(id, user.getId())
                .ifPresent(document -> {

                    // Delete reminder history first.
                    reminderLogRepository.deleteAllByDocumentId(
                            document.getId());

                    // Delete the uploaded file if it exists.
                    if (document.getStoredFileName() != null
                            && !document.getStoredFileName().isBlank()) {

                        try {
                            Path filePath = UPLOAD_DIR
                                    .resolve(document.getStoredFileName())
                                    .normalize();

                            if (filePath.startsWith(UPLOAD_DIR)) {
                                Files.deleteIfExists(filePath);
                            }

                        } catch (IOException ignored) {
                            // Database record can still be deleted.
                        }
                    }

                    // Delete the document after its reminder logs.
                    documentRepository.delete(document);
                });

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Document deleted successfully!");

        return "redirect:/";
    }

    private String getAllowedExtension(String filename) {

        if (filename == null) return null;

        String lower = filename.toLowerCase();

        if (lower.endsWith(".pdf")) return ".pdf";
        if (lower.endsWith(".jpg")) return ".jpg";
        if (lower.endsWith(".jpeg")) return ".jpeg";
        if (lower.endsWith(".png")) return ".png";

        return null;
    }

    private String safeHeaderName(String name) {

        if (name == null || name.isBlank()) {
            return "document";
        }

        return name.replace("\"", "")
                .replace("\r", "")
                .replace("\n", "");
    }
}
