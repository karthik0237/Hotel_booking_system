package com.karthik.hotelbooking.controller;

import com.karthik.hotelbooking.dto.ReviewDTO;
import com.karthik.hotelbooking.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@AllArgsConstructor
@Tag(name = "Reviews", description = "Review and rating management endpoints")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Create a new review", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReviewDTO> createReview(
            @Valid @RequestBody ReviewDTO reviewDTO,
            Authentication authentication) {
        // Get user ID from authentication context
        // For this example, we'll use a placeholder - in a real app, extract from JWT token
        Long userId = 1L; // This should come from the JWT token
        
        ReviewDTO createdReview = reviewService.createReview(userId, reviewDTO);
        return new ResponseEntity<>(createdReview, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get review by ID")
    public ResponseEntity<ReviewDTO> getReview(@PathVariable Long id) {
        ReviewDTO review = reviewService.getReviewById(id);
        return new ResponseEntity<>(review, HttpStatus.OK);
    }

    @GetMapping("/hotel/{hotelId}")
    @Operation(summary = "Get hotel reviews")
    public ResponseEntity<List<ReviewDTO>> getHotelReviews(@PathVariable Long hotelId) {
        List<ReviewDTO> reviews = reviewService.getHotelReviews(hotelId);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user reviews")
    public ResponseEntity<List<ReviewDTO>> getUserReviews(@PathVariable Long userId) {
        List<ReviewDTO> reviews = reviewService.getUserReviews(userId);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get all reviews")
    public ResponseEntity<List<ReviewDTO>> getAllReviews() {
        List<ReviewDTO> reviews = reviewService.getAllReviews();
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @GetMapping("/unverified/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get unverified reviews", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<ReviewDTO>> getUnverifiedReviews() {
        List<ReviewDTO> reviews = reviewService.getUnverifiedReviews();
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Update review", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReviewDTO> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewDTO reviewDTO) {
        ReviewDTO updatedReview = reviewService.updateReview(id, reviewDTO);
        return new ResponseEntity<>(updatedReview, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(summary = "Delete review", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{id}/verify")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Verify review", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ReviewDTO> verifyReview(@PathVariable Long id) {
        ReviewDTO review = reviewService.verifyReview(id);
        return new ResponseEntity<>(review, HttpStatus.OK);
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reject review", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> rejectReview(@PathVariable Long id) {
        reviewService.rejectReview(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/hotel/{hotelId}/rating")
    @Operation(summary = "Get hotel average rating")
    public ResponseEntity<Double> getHotelAverageRating(@PathVariable Long hotelId) {
        Double rating = reviewService.getHotelAverageRating(hotelId);
        return new ResponseEntity<>(rating, HttpStatus.OK);
    }

    @GetMapping("/hotel/{hotelId}/count")
    @Operation(summary = "Get hotel review count")
    public ResponseEntity<Long> getHotelReviewCount(@PathVariable Long hotelId) {
        Long count = reviewService.getHotelReviewCount(hotelId);
        return new ResponseEntity<>(count, HttpStatus.OK);
    }
}

