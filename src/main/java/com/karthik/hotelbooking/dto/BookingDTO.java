package com.karthik.hotelbooking.dto;

import com.karthik.hotelbooking.model.BookingStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingDTO {
    private Long id;
    
    private String bookingReference;
    
    @NotNull(message = "Room ID is required")
    private Long roomId;
    
    @NotNull(message = "Check-in date is required")
    private LocalDate checkInDate;
    
    @NotNull(message = "Check-out date is required")
    private LocalDate checkOutDate;
    
    private BookingStatus status;
    
    @Positive(message = "Total price must be positive")
    private BigDecimal totalPrice;
    
    private String specialRequests;
    
    @Positive(message = "Number of guests must be positive")
    private Integer numberOfGuests;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private LocalDateTime bookedAt;
    
    private LocalDateTime cancelledAt;
    
    private Long userId;
    
    private String userEmail;
    
    private String hotelName;
    
    private String roomNumber;
}

