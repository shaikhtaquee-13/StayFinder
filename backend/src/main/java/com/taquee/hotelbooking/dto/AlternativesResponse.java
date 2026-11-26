package com.taquee.hotelbooking.dto;

import java.time.LocalDate;
import java.util.List;

/** Suggestions shown when the requested stay is sold out. */
public record AlternativesResponse(
        LocalDate requestedCheckIn,
        LocalDate requestedCheckOut,
        int nights,
        List<DateSuggestion> otherDates,
        List<HotelResponse> otherHotels) {
}
