package com.taquee.hotelbooking.support;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import com.taquee.hotelbooking.domain.Hotel;
import com.taquee.hotelbooking.domain.RoomInventory;
import com.taquee.hotelbooking.domain.RoomType;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

/**
 * Creates a fresh hotel for each test, so tests never share inventory
 * and don't need cleaning up between runs.
 */
@Component
public class TestDataFactory {

    @PersistenceContext
    private EntityManager entityManager;

    private final TransactionTemplate transactionTemplate;
    private final Clock clock;

    public TestDataFactory(TransactionTemplate transactionTemplate, Clock clock) {
        this.transactionTemplate = transactionTemplate;
        this.clock = clock;
    }

    public LocalDate today() {
        return LocalDate.now(clock);
    }

    /** Creates a hotel with one room type and inventory for {@code days} nights starting at {@code firstNight}. */
    public Long createHotel(int totalRooms, BigDecimal pricePerNight, LocalDate firstNight, int days) {
        return transactionTemplate.execute(status -> {
            Hotel hotel = new Hotel("Test Hotel", "Testville", "1 Test Road", "Hotel used by automated tests");
            entityManager.persist(hotel);
            RoomType roomType = new RoomType(hotel, "Standard Room", pricePerNight, totalRooms);
            entityManager.persist(roomType);
            for (int i = 0; i < days; i++) {
                entityManager.persist(new RoomInventory(roomType, firstNight.plusDays(i), totalRooms));
            }
            return hotel.getId();
        });
    }
}
