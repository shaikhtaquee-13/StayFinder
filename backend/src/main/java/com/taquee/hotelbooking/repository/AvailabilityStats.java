package com.taquee.hotelbooking.repository;

/**
 * Aggregated inventory for one room type over a date range.
 *
 * @param roomTypeId    the room type
 * @param minFreeRooms  free rooms on the busiest night in the range
 * @param nightsCovered how many nights in the range have an inventory row
 */
public record AvailabilityStats(Long roomTypeId, Integer minFreeRooms, Long nightsCovered) {
}
