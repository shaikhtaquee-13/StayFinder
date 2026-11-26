package com.taquee.hotelbooking.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.taquee.hotelbooking.domain.RoomInventory;

public interface RoomInventoryRepository extends JpaRepository<RoomInventory, Long> {

    /** Free rooms on the busiest night of [checkIn, checkOut) for each room type. */
    @Query("""
            select new com.taquee.hotelbooking.repository.AvailabilityStats(
                       i.roomType.id, min(i.totalRooms - i.bookedRooms), count(i))
            from RoomInventory i
            where i.roomType.id in :roomTypeIds
              and i.stayDate >= :checkIn
              and i.stayDate < :checkOut
            group by i.roomType.id
            """)
    List<AvailabilityStats> findAvailability(@Param("roomTypeIds") Collection<Long> roomTypeIds,
                                             @Param("checkIn") LocalDate checkIn,
                                             @Param("checkOut") LocalDate checkOut);

    /** Per-night inventory for one room type between two dates (inclusive). */
    List<RoomInventory> findByRoomTypeIdAndStayDateBetweenOrderByStayDateAsc(Long roomTypeId,
                                                                             LocalDate from,
                                                                             LocalDate to);

    /**
     * Atomically takes one room for every night in [checkIn, checkOut) that still has a free room.
     * Returns the number of nights updated: if it is less than the number of nights, at least one
     * night was full and the caller must roll back.
     * The database row locks taken by this UPDATE serialise concurrent bookings of the same nights.
     */
    @Modifying
    @Query("""
            update RoomInventory i
               set i.bookedRooms = i.bookedRooms + 1
             where i.roomType.id = :roomTypeId
               and i.stayDate >= :checkIn
               and i.stayDate < :checkOut
               and i.bookedRooms < i.totalRooms
            """)
    int reserveOneRoom(@Param("roomTypeId") Long roomTypeId,
                       @Param("checkIn") LocalDate checkIn,
                       @Param("checkOut") LocalDate checkOut);

    /** Gives one room back for every night in [checkIn, checkOut). */
    @Modifying
    @Query("""
            update RoomInventory i
               set i.bookedRooms = i.bookedRooms - 1
             where i.roomType.id = :roomTypeId
               and i.stayDate >= :checkIn
               and i.stayDate < :checkOut
               and i.bookedRooms > 0
            """)
    int releaseOneRoom(@Param("roomTypeId") Long roomTypeId,
                       @Param("checkIn") LocalDate checkIn,
                       @Param("checkOut") LocalDate checkOut);
}
