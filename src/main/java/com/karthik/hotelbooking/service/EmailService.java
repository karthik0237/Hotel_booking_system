package com.karthik.hotelbooking.service;

import com.karthik.hotelbooking.model.Notification;
import com.karthik.hotelbooking.repository.NotificationRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final NotificationRepository notificationRepository;

    @Transactional
    public void sendSimpleEmail(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            message.setFrom("noreply@hotelbooking.com");

            mailSender.send(message);
            log.info("Email sent successfully to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send email to: {}", to, e);
        }
    }

    @Transactional
    public void sendHtmlEmail(String to, String subject, String htmlBody) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlBody, true);
            helper.setFrom("noreply@hotelbooking.com");

            mailSender.send(message);
            log.info("HTML email sent successfully to: {}", to);
        } catch (MessagingException e) {
            log.error("Failed to send HTML email to: {}", to, e);
        }
    }

    @Transactional
    public void sendWithNotification(Notification notification) {
        try {
            if (notification.getHtmlContent() != null && !notification.getHtmlContent().isEmpty()) {
                sendHtmlEmail(notification.getEmail(), notification.getSubject(), notification.getHtmlContent());
            } else {
                sendSimpleEmail(notification.getEmail(), notification.getSubject(), notification.getMessage());
            }

            notification.setSent(true);
            notification.setSentAt(java.time.LocalDateTime.now());
            notificationRepository.save(notification);
        } catch (Exception e) {
            notification.setSendError(e.getMessage());
            notificationRepository.save(notification);
            log.error("Failed to send notification email", e);
        }
    }
}

