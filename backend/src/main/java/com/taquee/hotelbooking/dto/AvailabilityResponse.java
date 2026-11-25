package com.taquee.hotelbooking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Availability and backend-calculated price for a specific stay. */
public record AvailabilityResponse(
        LocalDate checkIn,
        LocalDate checkOut,
        int nights,
        int availableRooms,
        boolean available,
        BigDecimal pricePerNight,
        BigDecimal totalAmount) {
}
