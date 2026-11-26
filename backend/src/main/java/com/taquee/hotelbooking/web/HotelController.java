package com.taquee.hotelbooking.web;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.taquee.hotelbooking.dto.AlternativesResponse;
import com.taquee.hotelbooking.dto.HotelResponse;
import com.taquee.hotelbooking.service.HotelService;

@RestController
@RequestMapping("/api")
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    /** GET /api/hotels?city=Mumbai&checkIn=2026-12-10&checkOut=2026-12-12 (all params optional) */
    @GetMapping("/hotels")
    public List<HotelResponse> searchHotels(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        return hotelService.searchHotels(city, checkIn, checkOut);
    }

    /** GET /api/hotels/1?checkIn=...&checkOut=... returns availability and total for those dates. */
    @GetMapping("/hotels/{id}")
    public HotelResponse getHotel(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        return hotelService.getHotel(id, checkIn, checkOut);
    }

    /** GET /api/hotels/6/alternatives?checkIn=...&checkOut=... - suggestions when those dates are sold out. */
    @GetMapping("/hotels/{id}/alternatives")
    public AlternativesResponse getAlternatives(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut) {
        return hotelService.findAlternatives(id, checkIn, checkOut);
    }

    /** GET /api/cities - for the location dropdown. */
    @GetMapping("/cities")
    public List<String> getCities() {
        return hotelService.getCities();
    }
}
