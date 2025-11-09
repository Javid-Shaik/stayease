package com.stayease.backend.service;


import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender emailSender;
    private final TemplateEngine templateEngine;
    private final String fromEmail;
    private final String domain;

    public EmailService(
            JavaMailSender emailSender,
            TemplateEngine templateEngine,
            @Value("${spring.mail.username}") String fromEmail,
            @Value("${app.domain:http://localhost:8080}") String domain) {
        this.emailSender = emailSender;
        this.templateEngine = templateEngine;
        this.fromEmail = fromEmail;
        this.domain = domain;
    }

    @Async
    public void sendOtp(String to, String otp) {
        try {
            Context context = new Context();
            context.setVariables(Map.of("otp", otp));
            String htmlContent = templateEngine.process("email/send-otp", context);
            sendHtmlMessage(to, "One Time Password", htmlContent);
            logger.info("OTP email sent successfully to: {}", to);
        } catch (Exception e) {
            logger.error("Failed to send otp email to {} :{}", to, e.getMessage(), e);
        }

    }

    @Async
    public void sendConfirmationEmail(String to, String token) {
        try {
            String confirmationUrl = domain + "/api/users/confirm?token=" + token;

            Context context = new Context();
            context.setVariables(Map.of(
                    "confirmationUrl", confirmationUrl));

            String htmlContent = templateEngine.process("email/confirmation-email", context);
            sendHtmlMessage(to, "Confirm your email address", htmlContent);
            logger.info("Confirmation email sent successfully to: {}", to);
        } catch (Exception e) {
            logger.error("Failed to send confirmation email to {}: {}", to, e.getMessage(), e);
            // Don't throw the exception as this is async
        }
    }

    @Async
    public void sendPasswordResetEmail(String to, String firbaseUrl) {
        try {

            Context context = new Context();
            context.setVariables(Map.of(
                    "resetUrl", firbaseUrl));

            String htmlContent = templateEngine.process("email/password-reset", context);
            sendHtmlMessage(to, "Reset Your Password", htmlContent);
            logger.info("Password reset email sent successfully to: {}", to);
        } catch (Exception e) {
            logger.error("Failed to send password reset email to {}: {}", to, e.getMessage(), e);
            // Don't throw the exception as this is async
        }
    }

    @Async
    public void sendNotificationEmail(String to, String subject, String message) {
        try {
            Context context = new Context();
            context.setVariables(Map.of(
                    "message", message));

            String htmlContent = templateEngine.process("email/notification", context);
            sendHtmlMessage(to, subject, htmlContent);
            logger.info("Notification email sent successfully to: {}", to);
        } catch (Exception e) {
            logger.error("Failed to send notification email to {}: {}", to, e.getMessage(), e);
            // Don't throw the exception as this is async
        }
    }

    private void sendHtmlMessage(String to, String subject, String htmlContent) throws MessagingException {
        try {
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            emailSender.send(message);
        } catch (MessagingException e) {
            logger.error("Error creating or sending email to {}: {}", to, e.getMessage(), e);
            throw e;
        }
    }
}
