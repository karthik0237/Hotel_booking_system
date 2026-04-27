package com.karthik.hotelbooking.controller;

import com.karthik.hotelbooking.dto.BookingDTO;
import com.karthik.hotelbooking.model.BookingStatus;
import com.karthik.hotelbooking.service.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bookings")
@AllArgsConstructor
@Tag(name = "Bookings", description = "Booking management endpoints")
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Operation(summary = "Create a new booking", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<BookingDTO> createBooking(
            @Valid @RequestBody BookingDTO bookingDTO,
            Authentication authentication) {
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        // Get user ID from authentication context
        // For this example, we'll use a placeholder - in a real app, extract from JWT token
        Long userId = 1L; // This should come from the JWT token
        
        BookingDTO createdBooking = bookingService.createBooking(userId, bookingDTO);
        return new ResponseEntity<>(createdBooking, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(summary = "Get booking by ID", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<BookingDTO> getBooking(@PathVariable Long id) {
        BookingDTO booking = bookingService.getBookingById(id);
        return new ResponseEntity<>(booking, HttpStatus.OK);
    }

    @GetMapping("/reference/{reference}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(summary = "Get booking by reference", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<BookingDTO> getBookingByReference(@PathVariable String reference) {
        BookingDTO booking = bookingService.getBookingByReference(reference);
        return new ResponseEntity<>(booking, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(summary = "Get user bookings", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<BookingDTO>> getUserBookings(@PathVariable Long userId) {
        List<BookingDTO> bookings = bookingService.getUserBookings(userId);
        return new ResponseEntity<>(bookings, HttpStatus.OK);
    }

    @GetMapping("/hotel/{hotelId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get hotel bookings", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<BookingDTO>> getHotelBookings(@PathVariable Long hotelId) {
        List<BookingDTO> bookings = bookingService.getHotelBookings(hotelId);
        return new ResponseEntity<>(bookings, HttpStatus.OK);
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get bookings by status", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<List<BookingDTO>> getBookingsByStatus(@PathVariable BookingStatus status) {
        List<BookingDTO> bookings = bookingService.getBookingsByStatus(status);
        return new ResponseEntity<>(bookings, HttpStatus.OK);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update booking status", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<BookingDTO> updateBookingStatus(
            @PathVariable Long id,
            @RequestParam BookingStatus status) {
        BookingDTO booking = bookingService.updateBookingStatus(id, status);
        return new ResponseEntity<>(booking, HttpStatus.OK);
    }

    @PutMapping("/{id}/confirm")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Confirm booking", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<BookingDTO> confirmBooking(@PathVariable Long id) {
        return updateBookingStatus(id, BookingStatus.CONFIRMED);
    }

    @PutMapping("/{id}/cancel")
    @PreAuthorize("hasRole('CUSTOMER') or hasRole('ADMIN')")
    @Operation(summary = "Cancel booking", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<BookingDTO> cancelBooking(@PathVariable Long id) {
        return updateBookingStatus(id, BookingStatus.CANCELLED);
    }
}

