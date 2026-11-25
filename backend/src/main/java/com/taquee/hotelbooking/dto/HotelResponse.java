package com.taquee.hotelbooking.dto;

import java.math.BigDecimal;
import java.util.List;

/** availability is null when the request did not include dates. */
public record HotelResponse(
        Long id,
        String name,
        String city,
        String address,
        String description,
        List<String> amenities,
        String roomTypeName,
        BigDecimal pricePerNight,
        int totalRooms,
        AvailabilityResponse availability) {
}
