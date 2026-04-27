package com.karthik.hotelbooking.repository;

import com.karthik.hotelbooking.model.Booking;
import com.karthik.hotelbooking.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByBookingReference(String bookingReference);
    
    List<Booking> findByUserId(Long userId);
    
    List<Booking> findByRoomId(Long roomId);
    
    List<Booking> findByStatus(BookingStatus status);
    
    List<Booking> findByUserIdAndStatus(Long userId, BookingStatus status);
    
    List<Booking> findByRoomIdAndStatus(Long roomId, BookingStatus status);
    
    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId AND b.status IN ('PENDING', 'CONFIRMED', 'CHECKED_IN') " +
           "AND ((b.checkInDate <= :checkOutDate AND b.checkOutDate >= :checkInDate))")
    List<Booking> findConflictingBookings(@Param("roomId") Long roomId, 
                                          @Param("checkInDate") LocalDate checkInDate,
                                          @Param("checkOutDate") LocalDate checkOutDate);
    
    List<Booking> findByRoomHotelId(Long hotelId);
    
    @Query("SELECT b FROM Booking b WHERE b.room.hotel.id = :hotelId AND b.status = :status")
    List<Booking> findByHotelAndStatus(@Param("hotelId") Long hotelId, @Param("status") BookingStatus status);
}

