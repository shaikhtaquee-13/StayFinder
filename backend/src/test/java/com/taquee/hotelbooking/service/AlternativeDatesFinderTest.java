package com.taquee.hotelbooking.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.taquee.hotelbooking.service.AlternativeDatesFinder.DateOption;

class AlternativeDatesFinderTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 10);

    private final AlternativeDatesFinder finder = new AlternativeDatesFinder();

    @Test
    void suggestsClosestStaysOfTheSameLength() {
        // 1 room per night for 30 nights, but the 10th and 11th are full.
        Map<LocalDate, Integer> free = roomsPerNight(DAY.minusDays(14), 30, 1);
        free.put(DAY, 0);
        free.put(DAY.plusDays(1), 0);
        Stay requested = new Stay(DAY, DAY.plusDays(2), 2);

        List<DateOption> options = finder.find(free, requested, 14, 3, (in, out) -> true);

        // -1 overlaps night 10, +1 overlaps night 11; -2 and +2 are the nearest free 2-night stays.
        assertThat(options).extracting(DateOption::offsetDays).containsExactly(-2, 2, -3);
        assertThat(options.get(0).checkIn()).isEqualTo(DAY.minusDays(2));
        assertThat(options.get(0).checkOut()).isEqualTo(DAY);
    }

    @Test
    void skipsDatesThatBreakTheBookingRules() {
        Map<LocalDate, Integer> free = roomsPerNight(DAY.minusDays(14), 30, 1);
        free.put(DAY, 0);
        Stay requested = new Stay(DAY, DAY.plusDays(1), 1);

        // Pretend anything before the requested date is in the past.
        List<DateOption> options = finder.find(free, requested, 14, 3, (in, out) -> !in.isBefore(DAY));

        assertThat(options).extracting(DateOption::offsetDays).containsExactly(1, 2, 3);
    }

    @Test
    void nightsWithoutInventoryCountAsUnavailable() {
        Map<LocalDate, Integer> free = new HashMap<>(); // no inventory at all
        Stay requested = new Stay(DAY, DAY.plusDays(2), 2);

        assertThat(finder.find(free, requested, 14, 3, (in, out) -> true)).isEmpty();
    }

    private static Map<LocalDate, Integer> roomsPerNight(LocalDate from, int nights, int rooms) {
        Map<LocalDate, Integer> map = new HashMap<>();
        for (int i = 0; i < nights; i++) {
            map.put(from.plusDays(i), rooms);
        }
        return map;
    }
}
