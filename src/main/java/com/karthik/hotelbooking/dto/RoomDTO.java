package com.karthik.hotelbooking.dto;

import com.karthik.hotelbooking.model.RoomStatus;
import com.karthik.hotelbooking.model.RoomType;
import jakarta.validation.constraints.NotBlank;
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
public class RoomDTO {
    private Long id;
    
    @NotBlank(message = "Room number is required")
    private String roomNumber;
    
    private RoomType roomType;
    
    private RoomStatus status;
    
    @Positive(message = "Capacity must be positive")
    private Integer capacity;
    
    @Positive(message = "Price per night must be positive")
    private BigDecimal pricePerNight;
    
    private String description;
    
    private String amenities;
    
    @Positive(message = "Floor number must be positive")
    private Integer floorNumber;
    
    private Boolean active;
    
    private Long hotelId;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}

