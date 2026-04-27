package com.karthik.hotelbooking.controller;

import com.karthik.hotelbooking.dto.RoomDTO;
import com.karthik.hotelbooking.model.RoomStatus;
import com.karthik.hotelbooking.model.RoomType;
import com.karthik.hotelbooking.service.RoomService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rooms")
@AllArgsConstructor
@Tag(name = "Rooms", description = "Room management endpoints")
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new room", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<RoomDTO> createRoom(@Valid @RequestBody RoomDTO roomDTO) {
        RoomDTO createdRoom = roomService.createRoom(roomDTO);
        return new ResponseEntity<>(createdRoom, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get room by ID")
    public ResponseEntity<RoomDTO> getRoom(@PathVariable Long id) {
        RoomDTO room = roomService.getRoomById(id);
        return new ResponseEntity<>(room, HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get all rooms")
    public ResponseEntity<List<RoomDTO>> getAllRooms() {
        List<RoomDTO> rooms = roomService.getAllRooms();
        return new ResponseEntity<>(rooms, HttpStatus.OK);
    }

    @GetMapping("/hotel/{hotelId}")
    @Operation(summary = "Get all rooms by hotel")
    public ResponseEntity<List<RoomDTO>> getRoomsByHotel(@PathVariable Long hotelId) {
        List<RoomDTO> rooms = roomService.getRoomsByHotel(hotelId);
        return new ResponseEntity<>(rooms, HttpStatus.OK);
    }

    @GetMapping("/hotel/{hotelId}/available")
    @Operation(summary = "Get available rooms by hotel")
    public ResponseEntity<List<RoomDTO>> getAvailableRoomsByHotel(@PathVariable Long hotelId) {
        List<RoomDTO> rooms = roomService.getAvailableRoomsByHotel(hotelId);
        return new ResponseEntity<>(rooms, HttpStatus.OK);
    }

    @GetMapping("/hotel/{hotelId}/type")
    @Operation(summary = "Get rooms by hotel and type")
    public ResponseEntity<List<RoomDTO>> getRoomsByType(
            @PathVariable Long hotelId,
            @RequestParam RoomType roomType) {
        List<RoomDTO> rooms = roomService.getRoomsByType(hotelId, roomType);
        return new ResponseEntity<>(rooms, HttpStatus.OK);
    }

    @GetMapping("/hotel/{hotelId}/capacity")
    @Operation(summary = "Get rooms by hotel and capacity")
    public ResponseEntity<List<RoomDTO>> getRoomsByCapacity(
            @PathVariable Long hotelId,
            @RequestParam Integer capacity) {
        List<RoomDTO> rooms = roomService.getRoomsByCapacity(hotelId, capacity);
        return new ResponseEntity<>(rooms, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update room", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<RoomDTO> updateRoom(@PathVariable Long id, @Valid @RequestBody RoomDTO roomDTO) {
        RoomDTO updatedRoom = roomService.updateRoom(id, roomDTO);
        return new ResponseEntity<>(updatedRoom, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete room", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> deleteRoom(@PathVariable Long id) {
        roomService.deleteRoom(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update room status", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> updateRoomStatus(
            @PathVariable Long id,
            @RequestParam RoomStatus status) {
        roomService.updateRoomStatus(id, status);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate room", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> activateRoom(@PathVariable Long id) {
        roomService.activateRoom(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate room", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> deactivateRoom(@PathVariable Long id) {
        roomService.deactivateRoom(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}

