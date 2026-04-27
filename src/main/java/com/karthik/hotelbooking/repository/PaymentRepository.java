package com.karthik.hotelbooking.repository;

import com.karthik.hotelbooking.model.Payment;
import com.karthik.hotelbooking.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByTransactionId(String transactionId);
    
    Optional<Payment> findByStripePaymentIntentId(String stripePaymentIntentId);
    
    List<Payment> findByBookingId(Long bookingId);
    
    List<Payment> findByUserId(Long userId);
    
    List<Payment> findByStatus(PaymentStatus status);
    
    List<Payment> findByUserIdAndStatus(Long userId, PaymentStatus status);
    
    @Query("SELECT p FROM Payment p WHERE p.booking.room.hotel.id = :hotelId")
    List<Payment> findByHotelId(@Param("hotelId") Long hotelId);
    
    @Query("SELECT p FROM Payment p WHERE p.booking.room.hotel.id = :hotelId AND p.status = :status")
    List<Payment> findByHotelIdAndStatus(@Param("hotelId") Long hotelId, @Param("status") PaymentStatus status);
}

