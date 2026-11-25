package com.taquee.hotelbooking.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.taquee.hotelbooking.domain.Hotel;

public interface HotelRepository extends JpaRepository<Hotel, Long> {

    List<Hotel> findAllByOrderByNameAsc();

    List<Hotel> findByCityContainingIgnoreCaseOrderByNameAsc(String city);

    @Query("select distinct h.city from Hotel h order by h.city")
    List<String> findDistinctCities();
}
