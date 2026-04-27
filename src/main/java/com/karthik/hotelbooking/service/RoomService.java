package com.karthik.hotelbooking.service;

import com.karthik.hotelbooking.dto.RoomDTO;
import com.karthik.hotelbooking.exception.ResourceNotFoundException;
import com.karthik.hotelbooking.model.Hotel;
import com.karthik.hotelbooking.model.Room;
import com.karthik.hotelbooking.model.RoomStatus;
import com.karthik.hotelbooking.model.RoomType;
import com.karthik.hotelbooking.repository.HotelRepository;
import com.karthik.hotelbooking.repository.RoomRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    @Transactional
    public RoomDTO createRoom(RoomDTO roomDTO) {
        Hotel hotel = hotelRepository.findById(roomDTO.getHotelId())
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", roomDTO.getHotelId()));

        Room room = Room.builder()
                .roomNumber(roomDTO.getRoomNumber())
                .roomType(roomDTO.getRoomType())
                .capacity(roomDTO.getCapacity())
                .pricePerNight(roomDTO.getPricePerNight())
                .description(roomDTO.getDescription())
                .amenities(roomDTO.getAmenities())
                .floorNumber(roomDTO.getFloorNumber())
                .hotel(hotel)
                .active(true)
                .status(RoomStatus.AVAILABLE)
                .build();

        Room savedRoom = roomRepository.save(room);
        return mapToDTO(savedRoom);
    }

    public RoomDTO getRoomById(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
        return mapToDTO(room);
    }

    public List<RoomDTO> getAllRooms() {
        return roomRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<RoomDTO> getRoomsByHotel(Long hotelId) {
        hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));
        
        return roomRepository.findByHotelIdAndActiveTrue(hotelId).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<RoomDTO> getAvailableRoomsByHotel(Long hotelId) {
        hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));
        
        return roomRepository.findByHotelIdAndStatus(hotelId, RoomStatus.AVAILABLE).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<RoomDTO> getRoomsByType(Long hotelId, RoomType roomType) {
        hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));
        
        return roomRepository.findAvailableRoomsByHotelAndType(hotelId, roomType).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public List<RoomDTO> getRoomsByCapacity(Long hotelId, Integer capacity) {
        hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel", "id", hotelId));
        
        return roomRepository.findAvailableRoomsByHotelAndCapacity(hotelId, capacity).stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public RoomDTO updateRoom(Long id, RoomDTO roomDTO) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));

        room.setRoomNumber(roomDTO.getRoomNumber());
        room.setRoomType(roomDTO.getRoomType());
        room.setCapacity(roomDTO.getCapacity());
        room.setPricePerNight(roomDTO.getPricePerNight());
        room.setDescription(roomDTO.getDescription());
        room.setAmenities(roomDTO.getAmenities());
        room.setFloorNumber(roomDTO.getFloorNumber());

        Room updatedRoom = roomRepository.save(room);
        return mapToDTO(updatedRoom);
    }

    @Transactional
    public void deleteRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
        roomRepository.delete(room);
    }

    @Transactional
    public void updateRoomStatus(Long id, RoomStatus status) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
        room.setStatus(status);
        roomRepository.save(room);
    }

    @Transactional
    public void activateRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
        room.setActive(true);
        roomRepository.save(room);
    }

    @Transactional
    public void deactivateRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room", "id", id));
        room.setActive(false);
        roomRepository.save(room);
    }

    private RoomDTO mapToDTO(Room room) {
        return RoomDTO.builder()
                .id(room.getId())
                .roomNumber(room.getRoomNumber())
                .roomType(room.getRoomType())
                .status(room.getStatus())
                .capacity(room.getCapacity())
                .pricePerNight(room.getPricePerNight())
                .description(room.getDescription())
                .amenities(room.getAmenities())
                .floorNumber(room.getFloorNumber())
                .active(room.getActive())
                .hotelId(room.getHotel().getId())
                .createdAt(room.getCreatedAt())
                .updatedAt(room.getUpdatedAt())
                .build();
    }
}

