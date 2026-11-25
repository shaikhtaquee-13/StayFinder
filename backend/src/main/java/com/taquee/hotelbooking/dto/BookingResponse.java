package com.taquee.hotelbooking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record BookingResponse(
        String bookingReference,
        String status,
        Long hotelId,
        String hotelName,
        String hotelCity,
        String roomTypeName,
        String guestName,
        String guestEmail,
        LocalDate checkIn,
        LocalDate checkOut,
        int nights,
        BigDecimal pricePerNight,
        BigDecimal totalAmount,
        LocalDateTime createdAt,
        LocalDateTime cancelledAt,
        boolean cancellable) {
}
