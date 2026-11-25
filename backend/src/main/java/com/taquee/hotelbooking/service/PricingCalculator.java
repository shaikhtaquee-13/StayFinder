package com.taquee.hotelbooking.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.stereotype.Component;

/** Pure pricing logic: total = price per night x number of nights. */
@Component
public class PricingCalculator {

    public BigDecimal calculateTotal(BigDecimal pricePerNight, int nights) {
        if (pricePerNight == null || pricePerNight.signum() <= 0) {
            throw new IllegalArgumentException("Price per night must be positive");
        }
        if (nights <= 0) {
            throw new IllegalArgumentException("Nights must be positive");
        }
        return pricePerNight.multiply(BigDecimal.valueOf(nights)).setScale(2, RoundingMode.HALF_UP);
    }
}
