package com.karthik.hotelbooking.repository;

import com.karthik.hotelbooking.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByHotelId(Long hotelId);
    
    List<Review> findByUserId(Long userId);
    
    List<Review> findByBookingId(Long bookingId);
    
    List<Review> findByHotelIdAndVerifiedTrue(Long hotelId);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.hotel.id = :hotelId AND r.verified = true")
    Double getAverageRatingByHotel(@Param("hotelId") Long hotelId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.hotel.id = :hotelId AND r.verified = true")
    Long getReviewCountByHotel(@Param("hotelId") Long hotelId);
}

