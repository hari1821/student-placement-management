package com.mits.student_placment.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    public EmailNotificationService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendApplicationConfirmation(
            String studentEmail,
            String studentName,
            String jobTitle) {

        sendEmail(
                studentEmail,
                "Placement Application Submitted",
                "Hello " + studentName + ",\n\n" +
                "Your application for " + jobTitle +
                " has been successfully submitted.\n\n" +
                "You can track your application status through your student dashboard.\n\n" +
                "Regards,\nPlacement Management Team"
        );
    }

    public void sendStatusNotification(
            String studentEmail,
            String studentName,
            String jobTitle,
            String status) {

        sendEmail(
                studentEmail,
                "Placement Application Status Updated",
                "Hello " + studentName + ",\n\n" +
                "Your application status for " + jobTitle +
                " has been updated to: " + status + ".\n\n" +
                "Please log in to your student dashboard for more information.\n\n" +
                "Regards,\nPlacement Management Team"
        );
    }

    public void sendNewDriveNotification(
            String studentEmail,
            String studentName,
            String jobTitle,
            String companyName) {

        sendEmail(
                studentEmail,
                "New Placement Opportunity",
                "Hello " + studentName + ",\n\n" +
                "A new placement opportunity is available.\n\n" +
                "Position: " + jobTitle + "\n" +
                "Company: " + companyName + "\n\n" +
                "Please log in to your student dashboard to check eligibility.\n\n" +
                "Regards,\nPlacement Management Team"
        );
    }

    private void sendEmail(
            String recipient,
            String subject,
            String body) {

        try {

            SimpleMailMessage message = new SimpleMailMessage();

            message.setFrom(senderEmail);
            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);

        } catch (Exception e) {

            // Log the failure without exposing credentials or blocking
            // the placement transaction.
            System.err.println(
                    "Email notification failed: " + e.getMessage()
            );

        }
    }
}