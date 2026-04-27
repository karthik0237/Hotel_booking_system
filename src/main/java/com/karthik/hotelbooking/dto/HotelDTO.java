package com.karthik.hotelbooking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HotelDTO {
    private Long id;
    
    @NotBlank(message = "Hotel name is required")
    private String name;
    
    private String description;
    
    @NotBlank(message = "Hotel address is required")
    private String address;
    
    @NotBlank(message = "City is required")
    private String city;
    
    @NotBlank(message = "Country is required")
    private String country;
    
    private String phoneNumber;
    
    @Email(message = "Email should be valid")
    @NotBlank(message = "Email is required")
    private String email;
    
    @Positive(message = "Star rating must be positive")
    private Double starRating;
    
    private Boolean active;
    
    private Long managerId;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}

