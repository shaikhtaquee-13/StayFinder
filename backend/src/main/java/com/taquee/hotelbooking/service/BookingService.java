package com.taquee.hotelbooking.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taquee.hotelbooking.domain.Booking;
import com.taquee.hotelbooking.domain.Hotel;
import com.taquee.hotelbooking.domain.RoomType;
import com.taquee.hotelbooking.dto.BookingResponse;
import com.taquee.hotelbooking.dto.CreateBookingRequest;
import com.taquee.hotelbooking.exception.ApiException;
import com.taquee.hotelbooking.repository.BookingRepository;
import com.taquee.hotelbooking.repository.HotelRepository;
import com.taquee.hotelbooking.repository.RoomInventoryRepository;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);
    private static final int MAX_REFERENCE_ATTEMPTS = 5;

    private final HotelRepository hotelRepository;
    private final BookingRepository bookingRepository;
    private final RoomInventoryRepository inventoryRepository;
    private final StayValidator stayValidator;
    private final PricingCalculator pricingCalculator;
    private final BookingReferenceGenerator referenceGenerator;
    private final Clock clock;

    public BookingService(HotelRepository hotelRepository, BookingRepository bookingRepository,
                          RoomInventoryRepository inventoryRepository, StayValidator stayValidator,
                          PricingCalculator pricingCalculator, BookingReferenceGenerator referenceGenerator,
                          Clock clock) {
        this.hotelRepository = hotelRepository;
        this.bookingRepository = bookingRepository;
        this.inventoryRepository = inventoryRepository;
        this.stayValidator = stayValidator;
        this.pricingCalculator = pricingCalculator;
        this.referenceGenerator = referenceGenerator;
        this.clock = clock;
    }

    /**
     * 1. validate dates  2. reserve one room per night atomically  3. price on the server  4. save.
     * If any night is full, the exception rolls back the whole transaction, including
     * nights that were already incremented.
     */
    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        Stay stay = stayValidator.validate(request.checkIn(), request.checkOut());

        Hotel hotel = hotelRepository.findById(request.hotelId())
                .orElseThrow(() -> ApiException.notFound("HOTEL_NOT_FOUND", "Hotel not found."));
        RoomType roomType = hotel.getRoomType();

        int nightsReserved = inventoryRepository.reserveOneRoom(roomType.getId(), stay.checkIn(), stay.checkOut());
        if (nightsReserved != stay.nights()) {
            throw ApiException.conflict("ROOM_UNAVAILABLE",
                    "Sorry, there are no rooms left at " + hotel.getName() + " for all of the selected nights.");
        }

        BigDecimal total = pricingCalculator.calculateTotal(roomType.getPricePerNight(), stay.nights());
        Booking booking = new Booking(
                generateUniqueReference(), roomType,
                request.guestName().trim(), normalizeEmail(request.guestEmail()),
                stay.checkIn(), stay.checkOut(), stay.nights(),
                roomType.getPricePerNight(), total, LocalDateTime.now(clock));
        bookingRepository.save(booking);

        log.info("Created booking {} for hotel {} ({} to {})",
                booking.getBookingReference(), hotel.getId(), stay.checkIn(), stay.checkOut());
        return toResponse(booking);
    }

    @Transactional(readOnly = true)
    public BookingResponse findBooking(String reference, String email) {
        Booking booking = bookingRepository.findByBookingReference(normalizeReference(reference))
                .filter(b -> b.getGuestEmail().equalsIgnoreCase(email.trim()))
                .orElseThrow(BookingService::bookingNotFound);
        return toResponse(booking);
    }

    @Transactional
    public BookingResponse cancelBooking(String reference, String email) {
        // Row lock: a second simultaneous cancel waits here, then sees CANCELLED.
        Booking booking = bookingRepository.findByReferenceForUpdate(normalizeReference(reference))
                .filter(b -> b.getGuestEmail().equalsIgnoreCase(email.trim()))
                .orElseThrow(BookingService::bookingNotFound);

        if (booking.isCancelled()) {
            throw ApiException.conflict("ALREADY_CANCELLED", "This booking has already been cancelled.");
        }
        if (!isCancellable(booking)) {
            throw ApiException.conflict("CANCELLATION_NOT_ALLOWED",
                    "This booking can no longer be cancelled because the stay has already started.");
        }

        int released = inventoryRepository.releaseOneRoom(
                booking.getRoomType().getId(), booking.getCheckIn(), booking.getCheckOut());
        if (released != booking.getNights()) {
            log.warn("Booking {}: released {} nights but expected {}",
                    booking.getBookingReference(), released, booking.getNights());
        }
        booking.cancel(LocalDateTime.now(clock));

        log.info("Cancelled booking {}", booking.getBookingReference());
        return toResponse(booking);
    }

    /** Assumption: a booking can be cancelled up to and including its check-in day. */
    private boolean isCancellable(Booking booking) {
        return !booking.isCancelled() && !stayValidator.today().isAfter(booking.getCheckIn());
    }

    private String generateUniqueReference() {
        for (int i = 0; i < MAX_REFERENCE_ATTEMPTS; i++) {
            String candidate = referenceGenerator.next();
            if (!bookingRepository.existsByBookingReference(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Could not generate a unique booking reference");
    }

    private BookingResponse toResponse(Booking booking) {
        RoomType roomType = booking.getRoomType();
        Hotel hotel = roomType.getHotel();
        return new BookingResponse(
                booking.getBookingReference(), booking.getStatus().name(),
                hotel.getId(), hotel.getName(), hotel.getCity(), roomType.getName(),
                booking.getGuestName(), booking.getGuestEmail(),
                booking.getCheckIn(), booking.getCheckOut(), booking.getNights(),
                booking.getPricePerNight(), booking.getTotalAmount(),
                booking.getCreatedAt(), booking.getCancelledAt(),
                isCancellable(booking));
    }

    private static ApiException bookingNotFound() {
        // Same message whether the reference or the email is wrong, so references can't be probed.
        return ApiException.notFound("BOOKING_NOT_FOUND",
                "No booking found for this reference and email address.");
    }

    private static String normalizeReference(String reference) {
        return reference.trim().toUpperCase(Locale.ROOT);
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
