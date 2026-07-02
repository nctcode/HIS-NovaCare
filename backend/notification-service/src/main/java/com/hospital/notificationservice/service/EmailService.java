package com.hospital.notificationservice.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:mock-user@gmail.com}")
    private String fromEmail;

    public void sendEmail(String to, String subject, String body) {
        log.info("[Email SMTP] Preparing email to: {}, subject: {}", to, subject);
        
        // If it's the mock user, just log and skip real dispatch to prevent connection timeout errors in dev environment
        if ("mock-user@gmail.com".equals(fromEmail) || to.endsWith("@example.com") || to.equals("mock-user@gmail.com")) {
            log.info("[Email Mock Fallback] Email content:\nSubject: {}\nBody:\n{}", subject, body);
            return;
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            
            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true); // Send as HTML

            mailSender.send(message);
            log.info("[Email SMTP] Email sent successfully to {}", to);
        } catch (Exception e) {
            log.error("[Email SMTP] Failed to send email to {}: {}", to, e.getMessage());
            // Fallback print to log so we don't lose the content during development
            log.info("[Email Fail Fallback] Subject: {}\nBody: {}", subject, body);
            throw new RuntimeException("Lỗi gửi email: " + e.getMessage(), e);
        }
    }
}
