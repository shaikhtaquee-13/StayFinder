package com.taquee.hotelbooking.service;

import java.time.LocalDate;

/** A validated stay. Nights are the dates in [checkIn, checkOut); check-out day is not charged. */
public record Stay(LocalDate checkIn, LocalDate checkOut, int nights) {
}
