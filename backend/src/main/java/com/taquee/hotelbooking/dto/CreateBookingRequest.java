package com.taquee.hotelbooking.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Note: there is deliberately no price field - the backend always calculates the total. */
public record CreateBookingRequest(
        @NotNull(message = "Hotel is required.")
        Long hotelId,

        @NotNull(message = "Check-in date is required.")
        LocalDate checkIn,

        @NotNull(message = "Check-out date is required.")
        LocalDate checkOut,

        @NotBlank(message = "Name is required.")
        @Size(max = 100, message = "Name must be at most 100 characters.")
        String guestName,

        @NotBlank(message = "Email is required.")
        @Email(message = "Enter a valid email address.")
        @Size(max = 255, message = "Email must be at most 255 characters.")
        String guestEmail) {
}
