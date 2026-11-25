package com.taquee.hotelbooking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Reference + email together act as a lightweight proof of ownership. */
public record BookingAccessRequest(
        @NotBlank(message = "Booking reference is required.")
        String reference,

        @NotBlank(message = "Email is required.")
        @Email(message = "Enter a valid email address.")
        String email) {
}
