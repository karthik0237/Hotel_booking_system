package com.karthik.hotelbooking.service;

import com.karthik.hotelbooking.dto.PaymentDTO;
import com.karthik.hotelbooking.exception.ResourceNotFoundException;
import com.karthik.hotelbooking.model.Booking;
import com.karthik.hotelbooking.model.Payment;
import com.karthik.hotelbooking.model.PaymentStatus;
import com.karthik.hotelbooking.model.User;
import com.karthik.hotelbooking.repository.BookingRepository;
import com.karthik.hotelbooking.repository.PaymentRepository;
import com.karthik.hotelbooking.repository.UserRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Transactional
    public PaymentDTO initializePayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", bookingId));

        User user = booking.getUser();

        Payment payment = Payment.builder()
                .transactionId(generateTransactionId())
                .booking(booking)
                .user(user)
                .amount(booking.getTotalPrice())
                .status(PaymentStatus.PENDING)
                .description("Payment for booking: " + booking.getBookingReference())
                .build();

        Payment savedPayment = paymentRepository.save(payment);
        return mapToDTO(savedPayment);
    }

    @Transactional
    public PaymentDTO processStripePayment(Long paymentId, String stripeToken) throws StripeException {
        Stripe.apiKey = stripeApiKey;

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));

        // Create payment intent
        Map<String, Object> intentParams = new HashMap<>();
        intentParams.put("amount", payment.getAmount().multiply(BigDecimal.valueOf(100)).longValue());
        intentParams.put("currency", "usd");
        intentParams.put("source", stripeToken);
        intentParams.put("description", payment.getDescription());
        intentParams.put("metadata", Map.of(
                "payment_id", payment.getId().toString(),
                "booking_reference", payment.getBooking().getBookingReference()
        ));

        try {
            PaymentIntent intent = PaymentIntent.create(intentParams);
            payment.setStripePaymentIntentId(intent.getId());
            payment.setStatus(PaymentStatus.PROCESSING);
            Payment updatedPayment = paymentRepository.save(payment);

            // Check if payment succeeded
            if ("succeeded".equals(intent.getStatus())) {
                payment.setStatus(PaymentStatus.COMPLETED);
                payment.setProcessedAt(java.time.LocalDateTime.now());
                paymentRepository.save(payment);

                // Send notification
                notificationService.sendPaymentConfirmationNotification(
                        payment.getUser().getEmail(),
                        payment.getBooking().getBookingReference(),
                        payment.getAmount()
                );
            }

            return mapToDTO(updatedPayment);
        } catch (StripeException e) {
            log.error("Stripe payment failed", e);
            payment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(payment);
            throw e;
        }
    }

    @Transactional
    public PaymentDTO completePayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));

        payment.setStatus(PaymentStatus.COMPLETED);
        payment.setProcessedAt(java.time.LocalDateTime.now());
        Payment completedPayment = paymentRepository.save(payment);

        // Send notification
        notificationService.sendPaymentConfirmationNotification(
                payment.getUser().getEmail(),
                payment.getBooking().getBookingReference(),
                payment.getAmount()
        );

        return mapToDTO(completedPayment);
    }

    @Transactional
    public void refundPayment(Long paymentId) throws StripeException {
        Stripe.apiKey = stripeApiKey;

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", paymentId));

        if (payment.getStripePaymentIntentId() != null) {
            PaymentIntent intent = PaymentIntent.retrieve(payment.getStripePaymentIntentId());
            // Refund logic would go here
        }

        payment.setStatus(PaymentStatus.REFUNDED);
        paymentRepository.save(payment);
    }

    public PaymentDTO getPaymentById(Long id) {
        Payment payment = paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment", "id", id));
        return mapToDTO(payment);
    }

    public List<PaymentDTO> getPaymentsByBooking(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<PaymentDTO> getPaymentsByUser(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        return paymentRepository.findByUserId(userId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<PaymentDTO> getPaymentsByStatus(PaymentStatus status) {
        return paymentRepository.findByStatus(status).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<PaymentDTO> getHotelPayments(Long hotelId) {
        return paymentRepository.findByHotelId(hotelId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private String generateTransactionId() {
        return "TXN" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }

    private PaymentDTO mapToDTO(Payment payment) {
        return PaymentDTO.builder()
                .id(payment.getId())
                .transactionId(payment.getTransactionId())
                .bookingId(payment.getBooking().getId())
                .userId(payment.getUser().getId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .stripePaymentIntentId(payment.getStripePaymentIntentId())
                .description(payment.getDescription())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .processedAt(payment.getProcessedAt())
                .build();
    }
}

