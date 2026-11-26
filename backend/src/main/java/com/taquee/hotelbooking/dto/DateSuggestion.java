package com.taquee.hotelbooking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** An alternative stay of the same length; offsetDays is negative for earlier, positive for later. */
public record DateSuggestion(
        LocalDate checkIn,
        LocalDate checkOut,
        int nights,
        int offsetDays,
        int availableRooms,
        BigDecimal totalAmount) {
}
