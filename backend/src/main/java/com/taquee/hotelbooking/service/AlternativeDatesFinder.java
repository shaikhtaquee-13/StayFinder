package com.taquee.hotelbooking.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;

import org.springframework.stereotype.Component;

/**
 * Surprise feature: when the requested dates are sold out, find the closest stays of the
 * same length (shifted earlier or later by a few days) that still have a free room.
 * Pure logic with no database access, so it is easy to unit test.
 */
@Component
public class AlternativeDatesFinder {

    public record DateOption(LocalDate checkIn, LocalDate checkOut, int offsetDays, int availableRooms) {
    }

    /**
     * @param freeRoomsByNight free rooms per night (nights without an entry count as unavailable)
     * @param requested        the sold-out stay
     * @param maxShiftDays     how far to look before/after the requested check-in
     * @param maxResults       how many options to return
     * @param isBookable       date rules a suggestion must satisfy (not in the past, within the window...)
     */
    public List<DateOption> find(Map<LocalDate, Integer> freeRoomsByNight, Stay requested,
                                 int maxShiftDays, int maxResults,
                                 BiPredicate<LocalDate, LocalDate> isBookable) {
        List<DateOption> options = new ArrayList<>();
        // Closest first: -1, +1, -2, +2, ...
        for (int distance = 1; distance <= maxShiftDays && options.size() < maxResults; distance++) {
            for (int offset : new int[] {-distance, distance}) {
                if (options.size() >= maxResults) {
                    break;
                }
                LocalDate checkIn = requested.checkIn().plusDays(offset);
                LocalDate checkOut = checkIn.plusDays(requested.nights());
                if (!isBookable.test(checkIn, checkOut)) {
                    continue;
                }
                int available = minFreeRooms(freeRoomsByNight, checkIn, checkOut);
                if (available > 0) {
                    options.add(new DateOption(checkIn, checkOut, offset, available));
                }
            }
        }
        return options;
    }

    private static int minFreeRooms(Map<LocalDate, Integer> freeRoomsByNight, LocalDate checkIn, LocalDate checkOut) {
        int min = Integer.MAX_VALUE;
        for (LocalDate night = checkIn; night.isBefore(checkOut); night = night.plusDays(1)) {
            int free = freeRoomsByNight.getOrDefault(night, 0);
            if (free <= 0) {
                return 0;
            }
            min = Math.min(min, free);
        }
        return min == Integer.MAX_VALUE ? 0 : min;
    }
}
