package com.karthik.hotelbooking.controller;

import com.karthik.hotelbooking.dto.PaymentDTO;
import com.karthik.hotelbooking.model.PaymentStatus;
import com.karthik.hotelbooking.service.PaymentService;
import com.stripe.exception.StripeException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
@AllArgsConstructor
@Tag(name = "Payments", description = "Payment management endpoints")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/initialize/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Initialize payment for booking", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<PaymentDTO> initializePayment(@PathVariable Long bookingId) {
        PaymentDTO payment = paymentService.initializePayment(bookingId);
        return new ResponseEntity<>(payment, HttpStatus.CREATED);
    }

    @PostMapping("/{paymentId}/stripe")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Process Stripe payment", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<PaymentDTO> processStripePayment(
            @PathVariable Long paymentId,
            @RequestParam String stripeToken) throws StripeException {
        PaymentDTO payment = paymentService.processStripePayment(paymentId, stripeToken);
        return new ResponseEntity<>(payment, HttpStatus.OK);
    }

    @PostMapping("/{paymentId}/complete")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(summary = "Mark payment as complete", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<PaymentDTO> completePayment(@PathVariable Long paymentId) {
        PaymentDTO payment = paymentService.completePayment(paymentId);
        return new ResponseEntity<>(payment, HttpStatus.OK);
    }

    @PostMapping("/{paymentId}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Refund payment", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<String> refundPayment(@PathVariable Long paymentId) throws StripeException {
        paymentService.refundPayment(paymentId);
        return new ResponseEntity<>("Payment refunded successfully", HttpStatus.OK);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(summary = "Get payment by ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<PaymentDTO> getPayment(@PathVariable Long id) {
        PaymentDTO payment = paymentService.getPaymentById(id);
        return new ResponseEntity<>(payment, HttpStatus.OK);
    }

    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(summary = "Get payments by booking", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<PaymentDTO>> getPaymentsByBooking(@PathVariable Long bookingId) {
        List<PaymentDTO> payments = paymentService.getPaymentsByBooking(bookingId);
        return new ResponseEntity<>(payments, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(summary = "Get user payments", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<PaymentDTO>> getPaymentsByUser(@PathVariable Long userId) {
        List<PaymentDTO> payments = paymentService.getPaymentsByUser(userId);
        return new ResponseEntity<>(payments, HttpStatus.OK);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get payments by status", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<PaymentDTO>> getPaymentsByStatus(@PathVariable PaymentStatus status) {
        List<PaymentDTO> payments = paymentService.getPaymentsByStatus(status);
        return new ResponseEntity<>(payments, HttpStatus.OK);
    }

    @GetMapping("/hotel/{hotelId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get hotel payments", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<PaymentDTO>> getHotelPayments(@PathVariable Long hotelId) {
        List<PaymentDTO> payments = paymentService.getHotelPayments(hotelId);
        return new ResponseEntity<>(payments, HttpStatus.OK);
    }
}

