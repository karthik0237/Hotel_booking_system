package com.karthik.hotelbooking.service;

import com.karthik.hotelbooking.dto.ReviewDTO;
import com.karthik.hotelbooking.exception.ResourceNotFoundException;
import com.karthik.hotelbooking.model.Booking;
import com.karthik.hotelbooking.model.Hotel;
import com.karthik.hotelbooking.model.Review;
import com.karthik.hotelbooking.model.User;
import com.karthik.hotelbooking.repository.BookingRepository;
import com.karthik.hotelbooking.repository.HotelRepository;
import com.karthik.hotelbooking.repository.ReviewRepository;
import com.karthik.hotelbooking.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final HotelService hotelService;

    @Transactional
    public ReviewDTO createReview(Long userId, ReviewDTO reviewDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Hotel hotel = hotelRepository.findById(reviewDTO.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", reviewDTO.getHotelId()));

        Booking booking = null;
        if (reviewDTO.getBookingId() != null) {
            booking = bookingRepository.findById(reviewDTO.getBookingId())
                    .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", reviewDTO.getBookingId()));
        }

        Review review = Review.builder()
                .user(user)
                .hotel(hotel)
                .booking(booking)
                .rating(reviewDTO.getRating())
                .title(reviewDTO.getTitle())
                .reviewText(reviewDTO.getReviewText())
                .verified(false)
                .build();

        Review savedReview = reviewRepository.save(review);

        // Update hotel rating
        hotelService.updateHotelRating(hotel.getId());

        return mapToDTO(savedReview);
    }

    public ReviewDTO getReviewById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));
        return mapToDTO(review);
    }

    public List<ReviewDTO> getHotelReviews(Long hotelId) {
        hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));

        return reviewRepository.findByHotelIdAndVerifiedTrue(hotelId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ReviewDTO> getUserReviews(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        return reviewRepository.findByUserId(userId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ReviewDTO> getAllReviews() {
        return reviewRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<ReviewDTO> getUnverifiedReviews() {
        return reviewRepository.findAll().stream()
                .filter(r -> !Boolean.TRUE.equals(r.getVerified()))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReviewDTO updateReview(Long id, ReviewDTO reviewDTO) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));

        review.setRating(reviewDTO.getRating());
        review.setTitle(reviewDTO.getTitle());
        review.setReviewText(reviewDTO.getReviewText());

        Review updatedReview = reviewRepository.save(review);

        // Update hotel rating
        hotelService.updateHotelRating(review.getHotel().getId());

        return mapToDTO(updatedReview);
    }

    @Transactional
    public void deleteReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));

        Long hotelId = review.getHotel().getId();
        reviewRepository.delete(review);

        // Update hotel rating
        hotelService.updateHotelRating(hotelId);
    }

    @Transactional
    public ReviewDTO verifyReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));

        review.setVerified(true);
        Review verifiedReview = reviewRepository.save(review);

        // Update hotel rating
        hotelService.updateHotelRating(review.getHotel().getId());

        return mapToDTO(verifiedReview);
    }

    @Transactional
    public void rejectReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));
        reviewRepository.delete(review);
    }

    public Double getHotelAverageRating(Long hotelId) {
        hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));

        Double avgRating = reviewRepository.getAverageRatingByHotel(hotelId);
        return avgRating != null ? avgRating : 0.0;
    }

    public Long getHotelReviewCount(Long hotelId) {
        hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));

        Long count = reviewRepository.getReviewCountByHotel(hotelId);
        return count != null ? count : 0L;
    }

    private ReviewDTO mapToDTO(Review review) {
        return ReviewDTO.builder()
                .id(review.getId())
                .hotelId(review.getHotel().getId())
                .userId(review.getUser().getId())
                .bookingId(review.getBooking() != null ? review.getBooking().getId() : null)
                .rating(review.getRating())
                .title(review.getTitle())
                .reviewText(review.getReviewText())
                .verified(review.getVerified())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .userName(review.getUser().getFirstName() + " " + review.getUser().getLastName())
                .hotelName(review.getHotel().getName())
                .build();
    }
}

