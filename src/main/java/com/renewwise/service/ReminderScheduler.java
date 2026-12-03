
package com.renewwise.service;

import com.renewwise.model.Document;
import com.renewwise.model.ReminderLog;
import com.renewwise.repository.DocumentRepository;
import com.renewwise.repository.ReminderLogRepository;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReminderScheduler {

    private final DocumentRepository documentRepository;
    private final ReminderLogRepository reminderLogRepository;
    private final EmailService emailService;

    public ReminderScheduler(
            DocumentRepository documentRepository,
            ReminderLogRepository reminderLogRepository,
            EmailService emailService) {

        this.documentRepository = documentRepository;
        this.reminderLogRepository = reminderLogRepository;
        this.emailService = emailService;
    }

    // Check immediately after startup and then every minute.
    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void checkExpiryDates() {

        LocalDate today = LocalDate.now();

        List<Document> documents = documentRepository.findAll();

        for (Document document : documents) {

            if (document.getExpiryDate() == null
                    || document.getUser() == null
                    || document.getCreatedAt() == null) {
                continue;
            }

            LocalDate expiryDate = document.getExpiryDate();

            LocalDate registeredDate =
                    document.getCreatedAt().toLocalDate();

            checkAndSend(
                    document, today, registeredDate,
                    expiryDate, 30, "30_DAYS"
            );

            checkAndSend(
                    document, today, registeredDate,
                    expiryDate, 7, "7_DAYS"
            );

            checkAndSend(
                    document, today, registeredDate,
                    expiryDate, 1, "1_DAY"
            );

            checkAndSend(
                    document, today, registeredDate,
                    expiryDate, 0, "EXPIRY_DAY"
            );
        }
    }

    private void checkAndSend(
            Document document,
            LocalDate today,
            LocalDate registeredDate,
            LocalDate expiryDate,
            int daysBefore,
            String reminderType) {

        LocalDate reminderDate =
                expiryDate.minusDays(daysBefore);

        // Do not send reminders scheduled before registration.
        if (registeredDate.isAfter(reminderDate)) {
            return;
        }

        // Wait until the reminder date arrives.
        if (today.isBefore(reminderDate)) {
            return;
        }

        boolean alreadySent =
                reminderLogRepository
                        .existsByDocumentIdAndReminderTypeAndExpiryDate(
                                document.getId(),
                                reminderType,
                                expiryDate
                        );

        if (alreadySent) {
            return;
        }

        String message;

        if (today.isAfter(reminderDate)) {
            message = "MISSED REMINDER: Your scheduled "
                    + daysBefore
                    + "-day reminder was missed while RenewWise "
                    + "was not running. Your document expires on "
                    + expiryDate + ".";
        } else if (daysBefore == 0) {
            message = "Your document expires today. Please renew it.";
        } else if (daysBefore == 1) {
            message = "Your document will expire tomorrow.";
        } else {
            message = "Your document will expire in "
                    + daysBefore + " days.";
        }

        try {

            String recipientEmail = document.getUser().getEmail();

            emailService.sendReminderEmail(
                    recipientEmail,
                    document.getDocumentName(),
                    message,
                    expiryDate.toString()
            );

            ReminderLog log = new ReminderLog();

            log.setDocument(document);
            log.setReminderType(reminderType);
            log.setExpiryDate(expiryDate);
            log.setSentAt(LocalDateTime.now());

            reminderLogRepository.save(log);

            System.out.println(
                    "RenewWise: " + reminderType
                    + " sent to " + recipientEmail
                    + " | Document: " + document.getDocumentName()
            );

        } catch (Exception ex) {

            System.err.println(
                    "Could not send " + reminderType
                    + " for document ID " + document.getId()
            );

            ex.printStackTrace();
        }
    }
}
