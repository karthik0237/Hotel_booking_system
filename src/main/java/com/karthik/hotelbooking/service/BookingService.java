package com.karthik.hotelbooking.service;

import com.karthik.hotelbooking.dto.BookingDTO;
import com.karthik.hotelbooking.exception.InvalidBookingException;
import com.karthik.hotelbooking.exception.ResourceNotFoundException;
import com.karthik.hotelbooking.exception.RoomNotAvailableException;
import com.karthik.hotelbooking.model.*;
import com.karthik.hotelbooking.repository.BookingRepository;
import com.karthik.hotelbooking.repository.RoomRepository;
import com.karthik.hotelbooking.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public BookingDTO createBooking(Long userId, BookingDTO bookingDTO) {
        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Validate room
        Room room = roomRepository.findById(bookingDTO.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", bookingDTO.getRoomId()));

        // Validate dates
        if (bookingDTO.getCheckInDate().isBefore(LocalDate.now())) {
            throw new InvalidBookingException("Check-in date cannot be in the past");
        }

        if (bookingDTO.getCheckOutDate().isBefore(bookingDTO.getCheckInDate()) || 
            bookingDTO.getCheckOutDate().equals(bookingDTO.getCheckInDate())) {
            throw new InvalidBookingException("Check-out date must be after check-in date");
        }

        // Check for conflicting bookings
        List<Booking> conflicts = bookingRepository.findConflictingBookings(
                room.getId(),
                bookingDTO.getCheckInDate(),
                bookingDTO.getCheckOutDate()
        );

        if (!conflicts.isEmpty()) {
            throw new RoomNotAvailableException("Room is not available for the selected dates");
        }

        // Calculate total price
        long numberOfDays = bookingDTO.getCheckOutDate().toEpochDay() - bookingDTO.getCheckInDate().toEpochDay();
        BigDecimal totalPrice = room.getPricePerNight().multiply(BigDecimal.valueOf(numberOfDays));

        // Create booking
        Booking booking = Booking.builder()
                .bookingReference(generateBookingReference())
                .user(user)
                .room(room)
                .checkInDate(bookingDTO.getCheckInDate())
                .checkOutDate(bookingDTO.getCheckOutDate())
                .status(BookingStatus.PENDING)
                .totalPrice(totalPrice)
                .specialRequests(bookingDTO.getSpecialRequests())
                .numberOfGuests(bookingDTO.getNumberOfGuests())
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        // Send notification
        notificationService.sendBookingConfirmationNotification(savedBooking);

        return mapToDTO(savedBooking);
    }

    public BookingDTO getBookingById(Long id) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", id));
        return mapToDTO(booking);
    }

    public BookingDTO getBookingByReference(String reference) {
        Booking booking = bookingRepository.findByBookingReference(reference)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "reference", reference));
        return mapToDTO(booking);
    }

    public List<BookingDTO> getUserBookings(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        return bookingRepository.findByUserId(userId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<BookingDTO> getHotelBookings(Long hotelId) {
        return bookingRepository.findByRoomHotelId(hotelId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<BookingDTO> getBookingsByStatus(BookingStatus status) {
        return bookingRepository.findByStatus(status).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public BookingDTO updateBookingStatus(Long id, BookingStatus status) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", id));

        booking.setStatus(status);
        Booking updatedBooking = bookingRepository.save(booking);

        // Send notification based on status change
        if (status == BookingStatus.CONFIRMED) {
            notificationService.sendBookingConfirmedNotification(updatedBooking);
        } else if (status == BookingStatus.CANCELLED) {
            booking.setCancelledAt(java.time.LocalDateTime.now());
            bookingRepository.save(booking);
            notificationService.sendBookingCancelledNotification(updatedBooking);
        }

        return mapToDTO(updatedBooking);
    }

    @Transactional
    public void cancelBooking(Long id) {
        updateBookingStatus(id, BookingStatus.CANCELLED);
    }

    @Transactional
    public void confirmBooking(Long id) {
        updateBookingStatus(id, BookingStatus.CONFIRMED);
    }

    private String generateBookingReference() {
        return "BK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private BookingDTO mapToDTO(Booking booking) {
        return BookingDTO.builder()
                .id(booking.getId())
                .bookingReference(booking.getBookingReference())
                .roomId(booking.getRoom().getId())
                .checkInDate(booking.getCheckInDate())
                .checkOutDate(booking.getCheckOutDate())
                .status(booking.getStatus())
                .totalPrice(booking.getTotalPrice())
                .specialRequests(booking.getSpecialRequests())
                .numberOfGuests(booking.getNumberOfGuests())
                .createdAt(booking.getCreatedAt())
                .updatedAt(booking.getUpdatedAt())
                .bookedAt(booking.getBookedAt())
                .cancelledAt(booking.getCancelledAt())
                .userId(booking.getUser().getId())
                .userEmail(booking.getUser().getEmail())
                .hotelName(booking.getRoom().getHotel().getName())
                .roomNumber(booking.getRoom().getRoomNumber())
                .build();
    }
}

