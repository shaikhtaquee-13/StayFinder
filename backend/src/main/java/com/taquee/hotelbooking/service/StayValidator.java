package com.taquee.hotelbooking.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

import com.taquee.hotelbooking.exception.ApiException;

/** Central place for all date rules, so search, quote and booking apply exactly the same checks. */
@Component
public class StayValidator {

    public static final int MAX_NIGHTS = 30;
    public static final int BOOKING_WINDOW_DAYS = 365;

    private final Clock clock;

    public StayValidator(Clock clock) {
        this.clock = clock;
    }

    public Stay validate(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw ApiException.badRequest("DATES_REQUIRED", "Check-in and check-out dates are required.");
        }
        LocalDate today = today();
        if (checkIn.isBefore(today)) {
            throw ApiException.badRequest("CHECK_IN_IN_PAST", "Check-in date cannot be in the past.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw ApiException.badRequest("INVALID_DATE_RANGE", "Check-out date must be after the check-in date.");
        }
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights > MAX_NIGHTS) {
            throw ApiException.badRequest("STAY_TOO_LONG",
                    "A single booking can be for at most " + MAX_NIGHTS + " nights.");
        }
        if (checkOut.isAfter(today.plusDays(BOOKING_WINDOW_DAYS))) {
            throw ApiException.badRequest("BEYOND_BOOKING_WINDOW",
                    "Bookings can be made up to " + BOOKING_WINDOW_DAYS + " days in advance.");
        }
        return new Stay(checkIn, checkOut, (int) nights);
    }

    /** Same rules as validate(), but returns false instead of throwing (used to filter suggestions). */
    public boolean isBookable(LocalDate checkIn, LocalDate checkOut) {
        LocalDate today = today();
        return checkIn != null && checkOut != null
                && !checkIn.isBefore(today)
                && checkOut.isAfter(checkIn)
                && ChronoUnit.DAYS.between(checkIn, checkOut) <= MAX_NIGHTS
                && !checkOut.isAfter(today.plusDays(BOOKING_WINDOW_DAYS));
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }
}
