package com.taquee.hotelbooking.domain;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/** How many rooms of a room type exist and are booked for one night. */
@Entity
@Table(name = "room_inventory",
       uniqueConstraints = @UniqueConstraint(columnNames = {"room_type_id", "stay_date"}))
public class RoomInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_type_id", nullable = false)
    private RoomType roomType;

    @Column(name = "stay_date", nullable = false)
    private LocalDate stayDate;

    @Column(name = "total_rooms", nullable = false)
    private int totalRooms;

    @Column(name = "booked_rooms", nullable = false)
    private int bookedRooms;

    protected RoomInventory() {
        // required by JPA
    }

    public RoomInventory(RoomType roomType, LocalDate stayDate, int totalRooms) {
        this.roomType = roomType;
        this.stayDate = stayDate;
        this.totalRooms = totalRooms;
        this.bookedRooms = 0;
    }

    public int getAvailableRooms() { return totalRooms - bookedRooms; }

    public Long getId() { return id; }
    public RoomType getRoomType() { return roomType; }
    public LocalDate getStayDate() { return stayDate; }
    public int getTotalRooms() { return totalRooms; }
    public int getBookedRooms() { return bookedRooms; }
}
