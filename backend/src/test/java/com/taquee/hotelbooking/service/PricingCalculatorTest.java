package com.taquee.hotelbooking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class PricingCalculatorTest {

    private final PricingCalculator calculator = new PricingCalculator();

    @Test
    void totalIsPricePerNightTimesNights() {
        BigDecimal total = calculator.calculateTotal(new BigDecimal("3200.00"), 3);

        assertThat(total).isEqualByComparingTo("9600.00");
    }

    @Test
    void totalAlwaysHasTwoDecimalPlaces() {
        BigDecimal total = calculator.calculateTotal(new BigDecimal("4800"), 1);

        assertThat(total.scale()).isEqualTo(2);
        assertThat(total).hasToString("4800.00");
    }

    @Test
    void handlesFractionalPricesWithoutFloatingPointErrors() {
        BigDecimal total = calculator.calculateTotal(new BigDecimal("1999.99"), 3);

        assertThat(total).hasToString("5999.97");
    }

    @Test
    void rejectsZeroNights() {
        assertThatThrownBy(() -> calculator.calculateTotal(new BigDecimal("1000.00"), 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNonPositivePrice() {
        assertThatThrownBy(() -> calculator.calculateTotal(BigDecimal.ZERO, 2))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
