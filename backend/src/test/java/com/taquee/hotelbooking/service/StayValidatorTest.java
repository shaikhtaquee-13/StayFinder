package com.taquee.hotelbooking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.LocalDate;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;

import com.taquee.hotelbooking.config.ClockConfig;
import com.taquee.hotelbooking.exception.ApiException;

/** Date rules, tested against a fixed "today" so results never depend on when the tests run. */
class StayValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    private final StayValidator validator = new StayValidator(Clock.fixed(
            TODAY.atStartOfDay(ClockConfig.HOTEL_ZONE).toInstant(), ClockConfig.HOTEL_ZONE));

    @Test
    void validStayCountsNightsExcludingCheckOutDay() {
        Stay stay = validator.validate(TODAY.plusDays(5), TODAY.plusDays(8));

        assertThat(stay.nights()).isEqualTo(3);
    }

    @Test
    void checkInTodayIsAllowed() {
        assertThat(validator.validate(TODAY, TODAY.plusDays(1)).nights()).isEqualTo(1);
    }

    @Test
    void checkInInThePastIsRejected() {
        assertRejected(() -> validator.validate(TODAY.minusDays(1), TODAY.plusDays(1)), "CHECK_IN_IN_PAST");
    }

    @Test
    void checkOutOnSameDayAsCheckInIsRejected() {
        assertRejected(() -> validator.validate(TODAY.plusDays(2), TODAY.plusDays(2)), "INVALID_DATE_RANGE");
    }

    @Test
    void checkOutBeforeCheckInIsRejected() {
        assertRejected(() -> validator.validate(TODAY.plusDays(5), TODAY.plusDays(3)), "INVALID_DATE_RANGE");
    }

    @Test
    void thirtyNightsIsAllowedButThirtyOneIsNot() {
        assertThat(validator.validate(TODAY, TODAY.plusDays(30)).nights()).isEqualTo(30);
        assertRejected(() -> validator.validate(TODAY, TODAY.plusDays(31)), "STAY_TOO_LONG");
    }

    @Test
    void stayBeyondBookingWindowIsRejected() {
        assertRejected(() -> validator.validate(TODAY.plusDays(364), TODAY.plusDays(366)), "BEYOND_BOOKING_WINDOW");
    }

    @Test
    void missingDatesAreRejected() {
        assertRejected(() -> validator.validate(null, TODAY.plusDays(1)), "DATES_REQUIRED");
    }

    private static void assertRejected(ThrowingCallable call, String expectedCode) {
        assertThatThrownBy(call)
                .isInstanceOf(ApiException.class)
                .extracting("code")
                .isEqualTo(expectedCode);
    }
}
