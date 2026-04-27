package com.karthik.hotelbooking.repository;

import com.karthik.hotelbooking.model.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {
    List<Hotel> findByActiveTrue();
    
    List<Hotel> findByCity(String city);
    
    List<Hotel> findByCityAndActiveTrue(String city);
    
    List<Hotel> findByCountry(String country);
    
    List<Hotel> findByNameContainingIgnoreCase(String name);
    
    List<Hotel> findByNameContainingIgnoreCaseAndActiveTrue(String name);
    
    List<Hotel> findByManagerId(Long managerId);
    
    @Query("SELECT h FROM Hotel h WHERE h.city = :city AND h.country = :country AND h.active = true")
    List<Hotel> findByCityAndCountry(@Param("city") String city, @Param("country") String country);
}

