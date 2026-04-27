package com.karthik.hotelbooking.controller;

import com.karthik.hotelbooking.dto.HotelDTO;
import com.karthik.hotelbooking.service.HotelService;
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
@RequestMapping("/hotels")
@AllArgsConstructor
@Tag(name = "Hotels", description = "Hotel management endpoints")
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new hotel", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<HotelDTO> createHotel(@Valid @RequestBody HotelDTO hotelDTO) {
        HotelDTO createdHotel = hotelService.createHotel(hotelDTO);
        return new ResponseEntity<>(createdHotel, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get hotel by ID")
    public ResponseEntity<HotelDTO> getHotel(@PathVariable Long id) {
        HotelDTO hotel = hotelService.getHotelById(id);
        return new ResponseEntity<>(hotel, HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get all hotels")
    public ResponseEntity<List<HotelDTO>> getAllHotels() {
        List<HotelDTO> hotels = hotelService.getAllHotels();
        return new ResponseEntity<>(hotels, HttpStatus.OK);
    }

    @GetMapping("/active/all")
    @Operation(summary = "Get all active hotels")
    public ResponseEntity<List<HotelDTO>> getActiveHotels() {
        List<HotelDTO> hotels = hotelService.getActiveHotels();
        return new ResponseEntity<>(hotels, HttpStatus.OK);
    }

    @GetMapping("/search")
    @Operation(summary = "Search hotels by city")
    public ResponseEntity<List<HotelDTO>> searchByCity(@RequestParam String city) {
        List<HotelDTO> hotels = hotelService.searchHotelsByCity(city);
        return new ResponseEntity<>(hotels, HttpStatus.OK);
    }

    @GetMapping("/search/name")
    @Operation(summary = "Search hotels by name")
    public ResponseEntity<List<HotelDTO>> searchByName(@RequestParam String name) {
        List<HotelDTO> hotels = hotelService.searchHotelsByName(name);
        return new ResponseEntity<>(hotels, HttpStatus.OK);
    }

    @GetMapping("/search/location")
    @Operation(summary = "Search hotels by city and country")
    public ResponseEntity<List<HotelDTO>> searchByCityAndCountry(
            @RequestParam String city,
            @RequestParam String country) {
        List<HotelDTO> hotels = hotelService.searchHotelsByCityAndCountry(city, country);
        return new ResponseEntity<>(hotels, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update hotel", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<HotelDTO> updateHotel(@PathVariable Long id, @Valid @RequestBody HotelDTO hotelDTO) {
        HotelDTO updatedHotel = hotelService.updateHotel(id, hotelDTO);
        return new ResponseEntity<>(updatedHotel, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete hotel", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id) {
        hotelService.deleteHotel(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate hotel", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> activateHotel(@PathVariable Long id) {
        hotelService.activateHotel(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate hotel", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> deactivateHotel(@PathVariable Long id) {
        hotelService.deactivateHotel(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}

