package com.karthik.hotelbooking.service;

import com.karthik.hotelbooking.model.Booking;
import com.karthik.hotelbooking.model.Notification;
import com.karthik.hotelbooking.model.NotificationType;
import com.karthik.hotelbooking.model.User;
import com.karthik.hotelbooking.repository.NotificationRepository;
import com.karthik.hotelbooking.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;

    @Transactional
    public void sendBookingConfirmationNotification(Booking booking) {
        User user = booking.getUser();
        
        String subject = "Booking Confirmation - " + booking.getBookingReference();
        String message = String.format(
                "Dear %s,\n\nYour booking for %s has been confirmed!\n\n" +
                "Booking Reference: %s\n" +
                "Hotel: %s\n" +
                "Room: %s\n" +
                "Check-in: %s\n" +
                "Check-out: %s\n" +
                "Total Price: $%.2f\n\n" +
                "Thank you for choosing us!",
                user.getFirstName(),
                booking.getRoom().getHotel().getName(),
                booking.getBookingReference(),
                booking.getRoom().getHotel().getName(),
                booking.getRoom().getRoomNumber(),
                booking.getCheckInDate(),
                booking.getCheckOutDate(),
                booking.getTotalPrice()
        );

        Notification notification = Notification.builder()
                .user(user)
                .email(user.getEmail())
                .type(NotificationType.BOOKING_CONFIRMATION)
                .subject(subject)
                .message(message)
                .booking(booking)
                .build();

        notificationRepository.save(notification);
        emailService.sendWithNotification(notification);
    }

    @Transactional
    public void sendBookingConfirmedNotification(Booking booking) {
        User user = booking.getUser();
        
        String subject = "Booking Confirmed - " + booking.getBookingReference();
        String message = String.format(
                "Dear %s,\n\nYour booking has been confirmed by our team!\n\n" +
                "Booking Reference: %s\n" +
                "Hotel: %s\n" +
                "Room: %s\n" +
                "Check-in: %s\n" +
                "Check-out: %s\n\n" +
                "We look forward to your arrival!",
                user.getFirstName(),
                booking.getBookingReference(),
                booking.getRoom().getHotel().getName(),
                booking.getRoom().getRoomNumber(),
                booking.getCheckInDate(),
                booking.getCheckOutDate()
        );

        Notification notification = Notification.builder()
                .user(user)
                .email(user.getEmail())
                .type(NotificationType.BOOKING_CONFIRMATION)
                .subject(subject)
                .message(message)
                .booking(booking)
                .build();

        notificationRepository.save(notification);
        emailService.sendWithNotification(notification);
    }

    @Transactional
    public void sendBookingCancelledNotification(Booking booking) {
        User user = booking.getUser();
        
        String subject = "Booking Cancelled - " + booking.getBookingReference();
        String message = String.format(
                "Dear %s,\n\nYour booking has been cancelled.\n\n" +
                "Booking Reference: %s\n" +
                "Hotel: %s\n" +
                "Room: %s\n" +
                "Original Check-in: %s\n" +
                "Original Check-out: %s\n\n" +
                "Please contact us if you have any questions.",
                user.getFirstName(),
                booking.getBookingReference(),
                booking.getRoom().getHotel().getName(),
                booking.getRoom().getRoomNumber(),
                booking.getCheckInDate(),
                booking.getCheckOutDate()
        );

        Notification notification = Notification.builder()
                .user(user)
                .email(user.getEmail())
                .type(NotificationType.BOOKING_CANCELLED)
                .subject(subject)
                .message(message)
                .booking(booking)
                .build();

        notificationRepository.save(notification);
        emailService.sendWithNotification(notification);
    }

    @Transactional
    public void sendPaymentConfirmationNotification(String to, String bookingRef, java.math.BigDecimal amount) {
        String subject = "Payment Confirmation - " + bookingRef;
        String message = String.format(
                "Your payment has been received successfully!\n\n" +
                "Booking Reference: %s\n" +
                "Amount: $%.2f\n\n" +
                "Thank you!",
                bookingRef,
                amount
        );

        emailService.sendSimpleEmail(to, subject, message);
    }

    @Transactional
    public void sendAdminNotification(String subject, String message) {
        List<User> admins = userRepository.findByRole(com.karthik.hotelbooking.model.UserRole.ADMIN);
        
        for (User admin : admins) {
            Notification notification = Notification.builder()
                    .user(admin)
                    .email(admin.getEmail())
                    .type(NotificationType.ADMIN_NEW_BOOKING)
                    .subject(subject)
                    .message(message)
                    .build();

            notificationRepository.save(notification);
            emailService.sendWithNotification(notification);
        }
    }

    public List<Notification> getUnsentNotifications() {
        return notificationRepository.findUnsentNotifications();
    }

    public void resendNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setSent(false);
        notification.setSendError(null);
        notificationRepository.save(notification);
        emailService.sendWithNotification(notification);
    }
}

