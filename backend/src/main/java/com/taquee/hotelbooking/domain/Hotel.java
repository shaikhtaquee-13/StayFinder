package com.taquee.hotelbooking.domain;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "hotels")
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 255)
    private String address;

    @Column(nullable = false, length = 1000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "hotel_amenities", joinColumns = @JoinColumn(name = "hotel_id"))
    @Column(name = "amenity", nullable = false, length = 50)
    private List<String> amenities = new ArrayList<>();

    @OneToMany(mappedBy = "hotel")
    private List<RoomType> roomTypes = new ArrayList<>();

    protected Hotel() {
        // required by JPA
    }

    public Hotel(String name, String city, String address, String description) {
        this.name = name;
        this.city = city;
        this.address = address;
        this.description = description;
    }

    /** The assignment uses a single room category per hotel. */
    public RoomType getRoomType() {
        if (roomTypes.isEmpty()) {
            throw new IllegalStateException("Hotel " + id + " has no room type configured");
        }
        return roomTypes.get(0);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public String getAddress() { return address; }
    public String getDescription() { return description; }
    public List<String> getAmenities() { return amenities; }
    public List<RoomType> getRoomTypes() { return roomTypes; }
}
