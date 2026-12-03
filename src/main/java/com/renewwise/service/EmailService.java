
package com.renewwise.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendReminderEmail(
            String recipientEmail,
            String documentName,
            String reminderMessage,
            String expiryDate) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(senderEmail);
        message.setTo(recipientEmail);

        message.setSubject(
                "RenewWise - Expiry Reminder: " + documentName
        );

        message.setText(
                "Hello,\n\n"
                + "This is an automatic reminder from RenewWise.\n\n"
                + "Document: " + documentName + "\n"
                + "Expiry Date: " + expiryDate + "\n\n"
                + reminderMessage + "\n\n"
                + "Please take the necessary steps to renew your document.\n\n"
                + "Regards,\n"
                + "RenewWise Team"
        );

        mailSender.send(message);
    }
}
