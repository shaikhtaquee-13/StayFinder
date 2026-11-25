package com.taquee.hotelbooking.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taquee.hotelbooking.domain.Hotel;
import com.taquee.hotelbooking.domain.RoomType;
import com.taquee.hotelbooking.dto.AvailabilityResponse;
import com.taquee.hotelbooking.dto.HotelResponse;
import com.taquee.hotelbooking.exception.ApiException;
import com.taquee.hotelbooking.repository.HotelRepository;

@Service
@Transactional(readOnly = true)
public class HotelService {

    private final HotelRepository hotelRepository;
    private final AvailabilityService availabilityService;
    private final StayValidator stayValidator;
    private final PricingCalculator pricingCalculator;

    public HotelService(HotelRepository hotelRepository, AvailabilityService availabilityService,
                        StayValidator stayValidator, PricingCalculator pricingCalculator) {
        this.hotelRepository = hotelRepository;
        this.availabilityService = availabilityService;
        this.stayValidator = stayValidator;
        this.pricingCalculator = pricingCalculator;
    }

    public List<HotelResponse> searchHotels(String city, LocalDate checkIn, LocalDate checkOut) {
        List<Hotel> hotels = (city == null || city.isBlank())
                ? hotelRepository.findAllByOrderByNameAsc()
                : hotelRepository.findByCityContainingIgnoreCaseOrderByNameAsc(city.trim());

        Stay stay = optionalStay(checkIn, checkOut);
        if (stay == null) {
            return hotels.stream().map(h -> toResponse(h, null)).toList();
        }

        List<Long> roomTypeIds = hotels.stream().map(h -> h.getRoomType().getId()).toList();
        Map<Long, Integer> available = availabilityService.availableRooms(roomTypeIds, stay);
        return hotels.stream()
                .map(h -> toResponse(h, availability(h.getRoomType(), stay, available.get(h.getRoomType().getId()))))
                .toList();
    }

    public HotelResponse getHotel(Long id, LocalDate checkIn, LocalDate checkOut) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("HOTEL_NOT_FOUND", "Hotel not found."));
        Stay stay = optionalStay(checkIn, checkOut);
        if (stay == null) {
            return toResponse(hotel, null);
        }
        RoomType roomType = hotel.getRoomType();
        int available = availabilityService.availableRooms(roomType.getId(), stay);
        return toResponse(hotel, availability(roomType, stay, available));
    }

    public List<String> getCities() {
        return hotelRepository.findDistinctCities();
    }

    /** Dates are optional for browsing, but if one is given, both must be given and valid. */
    private Stay optionalStay(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null && checkOut == null) {
            return null;
        }
        if (checkIn == null || checkOut == null) {
            throw ApiException.badRequest("DATES_INCOMPLETE",
                    "Provide both check-in and check-out dates, or neither.");
        }
        return stayValidator.validate(checkIn, checkOut);
    }

    private AvailabilityResponse availability(RoomType roomType, Stay stay, int availableRooms) {
        return new AvailabilityResponse(
                stay.checkIn(), stay.checkOut(), stay.nights(),
                availableRooms, availableRooms > 0,
                roomType.getPricePerNight(),
                pricingCalculator.calculateTotal(roomType.getPricePerNight(), stay.nights()));
    }

    private static HotelResponse toResponse(Hotel hotel, AvailabilityResponse availability) {
        RoomType roomType = hotel.getRoomType();
        return new HotelResponse(
                hotel.getId(), hotel.getName(), hotel.getCity(), hotel.getAddress(), hotel.getDescription(),
                List.copyOf(hotel.getAmenities()),
                roomType.getName(), roomType.getPricePerNight(), roomType.getTotalRooms(),
                availability);
    }
}
