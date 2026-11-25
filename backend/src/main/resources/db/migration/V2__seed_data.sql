INSERT INTO hotels (id, name, city, address, description) VALUES
(1, 'The Gateway Bay Hotel', 'Mumbai', 'Apollo Bunder, Colaba',
    'Heritage-style hotel overlooking the harbour, walking distance from the Gateway of India.'),
(2, 'Juhu Sands Residency', 'Mumbai', 'Juhu Tara Road, Juhu',
    'Relaxed beachside stay close to Juhu Beach, popular with families and business travellers.'),
(3, 'Palm Grove Beach Resort', 'Goa', 'Calangute Beach Road, Calangute',
    'Laid-back resort with a pool among coconut palms, two minutes from the beach.'),
(4, 'Amber Haveli', 'Jaipur', 'Near Hawa Mahal, Old City',
    'Restored haveli with Rajasthani interiors and a rooftop view of the Pink City.'),
(5, 'Koramangala Business Inn', 'Bengaluru', '80 Feet Road, Koramangala',
    'Modern hotel built for work trips, with fast Wi-Fi and quick access to tech parks.'),
(6, 'Pine Ridge Cottage', 'Manali', 'Old Manali Road, Manali',
    'Cosy mountain cottage with valley views. Only two rooms, so it sells out quickly.');

INSERT INTO hotel_amenities (hotel_id, amenity) VALUES
(1, 'Free Wi-Fi'), (1, 'Sea View'), (1, 'Restaurant'), (1, 'Spa'), (1, 'Air Conditioning'),
(2, 'Free Wi-Fi'), (2, 'Beach Access'), (2, 'Breakfast Included'), (2, 'Parking'),
(3, 'Swimming Pool'), (3, 'Beach Access'), (3, 'Bar'), (3, 'Free Wi-Fi'),
(4, 'Rooftop Restaurant'), (4, 'Free Wi-Fi'), (4, 'Airport Pickup'), (4, 'Air Conditioning'),
(5, 'Free Wi-Fi'), (5, 'Gym'), (5, 'Workspace'), (5, 'Breakfast Included'),
(6, 'Mountain View'), (6, 'Fireplace'), (6, 'Breakfast Included'), (6, 'Parking');

INSERT INTO room_types (id, hotel_id, name, price_per_night, total_rooms) VALUES
(1, 1, 'Deluxe Harbour Room', 7500.00, 8),
(2, 2, 'Superior Room',       5200.00, 5),
(3, 3, 'Garden Villa',        6400.00, 6),
(4, 4, 'Heritage Room',       4800.00, 4),
(5, 5, 'Executive Room',      3900.00, 10),
(6, 6, 'Valley View Room',    3200.00, 2);

-- Create inventory for the next 365 nights for every room type.
INSERT INTO room_inventory (room_type_id, stay_date, total_rooms, booked_rooms)
WITH RECURSIVE dates (d) AS (
    SELECT CURDATE()
    UNION ALL
    SELECT d + INTERVAL 1 DAY FROM dates WHERE d < CURDATE() + INTERVAL 364 DAY
)
SELECT rt.id, dates.d, rt.total_rooms, 0
FROM room_types rt
CROSS JOIN dates;