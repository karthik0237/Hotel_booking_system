package com.karthik.hotelbooking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewDTO {
    private Long id;
    
    private Long hotelId;
    
    private Long userId;
    
    private Long bookingId;
    
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must not exceed 5")
    private Integer rating;
    
    @NotBlank(message = "Review title is required")
    private String title;
    
    @NotBlank(message = "Review text is required")
    private String reviewText;
    
    private Boolean verified;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    private String userName;
    
    private String hotelName;
}

