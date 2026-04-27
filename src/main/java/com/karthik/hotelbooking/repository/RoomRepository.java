package com.karthik.hotelbooking.repository;

import com.karthik.hotelbooking.model.Room;
import com.karthik.hotelbooking.model.RoomStatus;
import com.karthik.hotelbooking.model.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByRoomNumber(String roomNumber);
    
    List<Room> findByHotelId(Long hotelId);
    
    List<Room> findByHotelIdAndActiveTrue(Long hotelId);
    
    List<Room> findByStatus(RoomStatus status);
    
    List<Room> findByRoomType(RoomType roomType);
    
    List<Room> findByHotelIdAndRoomType(Long hotelId, RoomType roomType);
    
    List<Room> findByHotelIdAndStatus(Long hotelId, RoomStatus status);
    
    @Query("SELECT r FROM Room r WHERE r.hotel.id = :hotelId AND r.status = 'AVAILABLE' AND r.capacity >= :capacity")
    List<Room> findAvailableRoomsByHotelAndCapacity(@Param("hotelId") Long hotelId, @Param("capacity") Integer capacity);
    
    @Query("SELECT r FROM Room r WHERE r.hotel.id = :hotelId AND r.status = 'AVAILABLE' AND r.roomType = :roomType")
    List<Room> findAvailableRoomsByHotelAndType(@Param("hotelId") Long hotelId, @Param("roomType") RoomType roomType);
}

