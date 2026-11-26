package com.taquee.hotelbooking.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taquee.hotelbooking.domain.Hotel;
import com.taquee.hotelbooking.domain.RoomInventory;
import com.taquee.hotelbooking.domain.RoomType;
import com.taquee.hotelbooking.dto.AlternativesResponse;
import com.taquee.hotelbooking.dto.AvailabilityResponse;
import com.taquee.hotelbooking.dto.DateSuggestion;
import com.taquee.hotelbooking.dto.HotelResponse;
import com.taquee.hotelbooking.exception.ApiException;
import com.taquee.hotelbooking.repository.HotelRepository;
import com.taquee.hotelbooking.repository.RoomInventoryRepository;

@Service
@Transactional(readOnly = true)
public class HotelService {

    /** Look up to this many days before/after the requested check-in for alternative dates. */
    static final int ALTERNATIVE_SHIFT_DAYS = 14;
    static final int MAX_DATE_SUGGESTIONS = 3;

    private final HotelRepository hotelRepository;
    private final RoomInventoryRepository inventoryRepository;
    private final AvailabilityService availabilityService;
    private final StayValidator stayValidator;
    private final PricingCalculator pricingCalculator;
    private final AlternativeDatesFinder alternativeDatesFinder;

    public HotelService(HotelRepository hotelRepository, RoomInventoryRepository inventoryRepository,
                        AvailabilityService availabilityService, StayValidator stayValidator,
                        PricingCalculator pricingCalculator, AlternativeDatesFinder alternativeDatesFinder) {
        this.hotelRepository = hotelRepository;
        this.inventoryRepository = inventoryRepository;
        this.availabilityService = availabilityService;
        this.stayValidator = stayValidator;
        this.pricingCalculator = pricingCalculator;
        this.alternativeDatesFinder = alternativeDatesFinder;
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

    /**
     * Surprise feature: for a sold-out stay, suggest (1) the nearest dates of the same length at this
     * hotel and (2) other hotels in the same city that have a room for the original dates.
     */
    public AlternativesResponse findAlternatives(Long hotelId, LocalDate checkIn, LocalDate checkOut) {
        Stay stay = stayValidator.validate(checkIn, checkOut);
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> ApiException.notFound("HOTEL_NOT_FOUND", "Hotel not found."));
        RoomType roomType = hotel.getRoomType();

        // One query loads every night we might need: from (checkIn - shift) to (checkOut + shift).
        Map<LocalDate, Integer> freeRoomsByNight = inventoryRepository
                .findByRoomTypeIdAndStayDateBetweenOrderByStayDateAsc(roomType.getId(),
                        stay.checkIn().minusDays(ALTERNATIVE_SHIFT_DAYS),
                        stay.checkOut().plusDays(ALTERNATIVE_SHIFT_DAYS))
                .stream()
                .collect(Collectors.toMap(RoomInventory::getStayDate, RoomInventory::getAvailableRooms));

        List<DateSuggestion> otherDates = alternativeDatesFinder
                .find(freeRoomsByNight, stay, ALTERNATIVE_SHIFT_DAYS, MAX_DATE_SUGGESTIONS, stayValidator::isBookable)
                .stream()
                .map(option -> new DateSuggestion(option.checkIn(), option.checkOut(), stay.nights(),
                        option.offsetDays(), option.availableRooms(),
                        pricingCalculator.calculateTotal(roomType.getPricePerNight(), stay.nights())))
                .toList();

        List<Hotel> sameCity = hotelRepository.findByCityContainingIgnoreCaseOrderByNameAsc(hotel.getCity())
                .stream()
                .filter(other -> !other.getId().equals(hotel.getId()))
                .toList();
        Map<Long, Integer> available = availabilityService.availableRooms(
                sameCity.stream().map(h -> h.getRoomType().getId()).toList(), stay);
        List<HotelResponse> otherHotels = sameCity.stream()
                .filter(h -> available.get(h.getRoomType().getId()) > 0)
                .map(h -> toResponse(h, availability(h.getRoomType(), stay, available.get(h.getRoomType().getId()))))
                .toList();

        return new AlternativesResponse(stay.checkIn(), stay.checkOut(), stay.nights(), otherDates, otherHotels);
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
