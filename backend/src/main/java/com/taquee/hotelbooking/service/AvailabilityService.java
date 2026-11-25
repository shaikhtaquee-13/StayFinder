package com.taquee.hotelbooking.service;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.taquee.hotelbooking.repository.AvailabilityStats;
import com.taquee.hotelbooking.repository.RoomInventoryRepository;

/** Read-side availability: how many rooms are free for every night of a stay. */
@Service
public class AvailabilityService {

    private final RoomInventoryRepository inventoryRepository;

    public AvailabilityService(RoomInventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    /** roomTypeId -> rooms free on every night of the stay (0 if any night is full or missing). */
    public Map<Long, Integer> availableRooms(Collection<Long> roomTypeIds, Stay stay) {
        Map<Long, Integer> result = new HashMap<>();
        roomTypeIds.forEach(id -> result.put(id, 0));
        if (roomTypeIds.isEmpty()) {
            return result;
        }
        List<AvailabilityStats> stats =
                inventoryRepository.findAvailability(roomTypeIds, stay.checkIn(), stay.checkOut());
        for (AvailabilityStats s : stats) {
            result.put(s.roomTypeId(), toAvailableRooms(s, stay));
        }
        return result;
    }

    public int availableRooms(Long roomTypeId, Stay stay) {
        return availableRooms(List.of(roomTypeId), stay).get(roomTypeId);
    }

    private static int toAvailableRooms(AvailabilityStats stats, Stay stay) {
        // A night with no inventory row (outside the booking window) counts as unavailable.
        if (stats.nightsCovered() < stay.nights() || stats.minFreeRooms() == null) {
            return 0;
        }
        return Math.max(0, stats.minFreeRooms());
    }
}
