CREATE TABLE hotels (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    name        VARCHAR(150)  NOT NULL,
    city        VARCHAR(100)  NOT NULL,
    address     VARCHAR(255)  NOT NULL,
    description VARCHAR(1000) NOT NULL,
    PRIMARY KEY (id),
    INDEX idx_hotels_city (city)
);

CREATE TABLE hotel_amenities (
    hotel_id BIGINT      NOT NULL,
    amenity  VARCHAR(50) NOT NULL,
    PRIMARY KEY (hotel_id, amenity),
    CONSTRAINT fk_amenity_hotel FOREIGN KEY (hotel_id) REFERENCES hotels (id) ON DELETE CASCADE
);

CREATE TABLE room_types (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    hotel_id        BIGINT        NOT NULL,
    name            VARCHAR(100)  NOT NULL,
    price_per_night DECIMAL(10,2) NOT NULL,
    total_rooms     INT           NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_room_type_hotel FOREIGN KEY (hotel_id) REFERENCES hotels (id),
    CONSTRAINT chk_room_type_price CHECK (price_per_night > 0),
    CONSTRAINT chk_room_type_total CHECK (total_rooms > 0)
);

-- One row per room type per night. booked_rooms can never exceed total_rooms.
CREATE TABLE room_inventory (
    id           BIGINT NOT NULL AUTO_INCREMENT,
    room_type_id BIGINT NOT NULL,
    stay_date    DATE   NOT NULL,
    total_rooms  INT    NOT NULL,
    booked_rooms INT    NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uq_inventory_room_date UNIQUE (room_type_id, stay_date),
    CONSTRAINT fk_inventory_room_type FOREIGN KEY (room_type_id) REFERENCES room_types (id),
    CONSTRAINT chk_inventory_capacity CHECK (booked_rooms >= 0 AND booked_rooms <= total_rooms)
);

CREATE TABLE bookings (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    booking_reference VARCHAR(12)   NOT NULL,
    room_type_id      BIGINT        NOT NULL,
    guest_name        VARCHAR(100)  NOT NULL,
    guest_email       VARCHAR(255)  NOT NULL,
    check_in          DATE          NOT NULL,
    check_out         DATE          NOT NULL,
    nights            INT           NOT NULL,
    price_per_night   DECIMAL(10,2) NOT NULL,
    total_amount      DECIMAL(10,2) NOT NULL,
    status            VARCHAR(20)   NOT NULL,
    created_at        DATETIME      NOT NULL,
    cancelled_at      DATETIME      NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_booking_reference UNIQUE (booking_reference),
    CONSTRAINT fk_booking_room_type FOREIGN KEY (room_type_id) REFERENCES room_types (id),
    CONSTRAINT chk_booking_dates CHECK (check_out > check_in),
    CONSTRAINT chk_booking_status CHECK (status IN ('CONFIRMED', 'CANCELLED'))
);