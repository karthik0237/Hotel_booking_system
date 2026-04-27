package com.karthik.hotelbooking.dto;

import com.karthik.hotelbooking.model.PaymentMethod;
import com.karthik.hotelbooking.model.PaymentStatus;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentDTO {
    private Long id;
    
    private String transactionId;
    
    private Long bookingId;
    
    private Long userId;
    
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;
    
    private PaymentMethod paymentMethod;
    
    private PaymentStatus status;
    
    private String stripePaymentIntentId;
    
    private String description;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private LocalDateTime processedAt;
}

