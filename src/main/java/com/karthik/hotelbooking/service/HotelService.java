package com.karthik.hotelbooking.service;

import com.karthik.hotelbooking.dto.HotelDTO;
import com.karthik.hotelbooking.exception.ResourceNotFoundException;
import com.karthik.hotelbooking.model.Hotel;
import com.karthik.hotelbooking.model.User;
import com.karthik.hotelbooking.repository.HotelRepository;
import com.karthik.hotelbooking.repository.UserRepository;
import com.karthik.hotelbooking.repository.ReviewRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    @Transactional
    public HotelDTO createHotel(HotelDTO hotelDTO) {
        User manager = null;
        if (hotelDTO.getManagerId() != null) {
            manager = userRepository.findById(hotelDTO.getManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", hotelDTO.getManagerId()));
        }

        Hotel hotel = Hotel.builder()
                .name(hotelDTO.getName())
                .description(hotelDTO.getDescription())
                .address(hotelDTO.getAddress())
                .city(hotelDTO.getCity())
                .country(hotelDTO.getCountry())
                .phoneNumber(hotelDTO.getPhoneNumber())
                .email(hotelDTO.getEmail())
                .starRating(hotelDTO.getStarRating())
                .manager(manager)
                .active(true)
                .build();

        Hotel savedHotel = hotelRepository.save(hotel);
        return mapToDTO(savedHotel);
    }

    public HotelDTO getHotelById(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
        return mapToDTO(hotel);
    }

    public List<HotelDTO> getAllHotels() {
        return hotelRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<HotelDTO> getActiveHotels() {
        return hotelRepository.findByActiveTrue().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<HotelDTO> searchHotelsByCity(String city) {
        return hotelRepository.findByCityAndActiveTrue(city).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<HotelDTO> searchHotelsByName(String name) {
        return hotelRepository.findByNameContainingIgnoreCaseAndActiveTrue(name).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<HotelDTO> searchHotelsByCityAndCountry(String city, String country) {
        return hotelRepository.findByCityAndCountry(city, country).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public HotelDTO updateHotel(Long id, HotelDTO hotelDTO) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));

        hotel.setName(hotelDTO.getName());
        hotel.setDescription(hotelDTO.getDescription());
        hotel.setAddress(hotelDTO.getAddress());
        hotel.setCity(hotelDTO.getCity());
        hotel.setCountry(hotelDTO.getCountry());
        hotel.setPhoneNumber(hotelDTO.getPhoneNumber());
        hotel.setEmail(hotelDTO.getEmail());

        Hotel updatedHotel = hotelRepository.save(hotel);
        return mapToDTO(updatedHotel);
    }

    @Transactional
    public void deleteHotel(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
        hotelRepository.delete(hotel);
    }

    @Transactional
    public void activateHotel(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
        hotel.setActive(true);
        hotelRepository.save(hotel);
    }

    @Transactional
    public void deactivateHotel(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
        hotel.setActive(false);
        hotelRepository.save(hotel);
    }

    @Transactional
    public void updateHotelRating(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", id));
        
        Double avgRating = reviewRepository.getAverageRatingByHotel(id);
        if (avgRating != null) {
            hotel.setStarRating(avgRating);
            hotelRepository.save(hotel);
        }
    }

    private HotelDTO mapToDTO(Hotel hotel) {
        return HotelDTO.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .description(hotel.getDescription())
                .address(hotel.getAddress())
                .city(hotel.getCity())
                .country(hotel.getCountry())
                .phoneNumber(hotel.getPhoneNumber())
                .email(hotel.getEmail())
                .starRating(hotel.getStarRating())
                .active(hotel.getActive())
                .managerId(hotel.getManager() != null ? hotel.getManager().getId() : null)
                .createdAt(hotel.getCreatedAt())
                .updatedAt(hotel.getUpdatedAt())
                .build();
    }
}

