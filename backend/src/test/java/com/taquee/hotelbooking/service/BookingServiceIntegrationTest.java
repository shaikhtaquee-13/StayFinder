package com.taquee.hotelbooking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.taquee.hotelbooking.dto.BookingResponse;
import com.taquee.hotelbooking.dto.CreateBookingRequest;
import com.taquee.hotelbooking.exception.ApiException;
import com.taquee.hotelbooking.support.TestDataFactory;

/**
 * Booking, availability and cancellation rules against a real (in-memory) database,
 * using real transactions.
 */
@SpringBootTest
class BookingServiceIntegrationTest {

    private static final String EMAIL = "guest@example.com";
    private static final BigDecimal PRICE = new BigDecimal("2500.00");

    @Autowired
    private BookingService bookingService;

    @Autowired
    private HotelService hotelService;

    @Autowired
    private TestDataFactory testData;

    @Test
    void bookingIsPricedOnTheServerAndReducesAvailability() {
        Long hotelId = testData.createHotel(3, PRICE, night(0), 10);

        BookingResponse booking = bookingService.createBooking(request(hotelId, night(0), night(3)));

        assertThat(booking.bookingReference()).matches("HB-[A-Z2-9]{8}");
        assertThat(booking.status()).isEqualTo("CONFIRMED");
        assertThat(booking.nights()).isEqualTo(3);
        assertThat(booking.totalAmount()).isEqualByComparingTo("7500.00");
        assertThat(availableRooms(hotelId, night(0), night(3))).isEqualTo(2);
    }

    @Test
    void bookingIsRejectedWhenNoRoomsAreLeft() {
        Long hotelId = testData.createHotel(1, PRICE, night(0), 10);
        bookingService.createBooking(request(hotelId, night(0), night(2)));

        assertRejected(() -> bookingService.createBooking(request(hotelId, night(0), night(2))), "ROOM_UNAVAILABLE");
    }

    @Test
    void checkOutDayCanBeBookedByTheNextGuestButOverlappingNightsCannot() {
        Long hotelId = testData.createHotel(1, PRICE, night(0), 10);
        bookingService.createBooking(request(hotelId, night(0), night(2)));

        // Starts on the previous guest's check-out day: no shared night, so allowed.
        BookingResponse next = bookingService.createBooking(request(hotelId, night(2), night(4)));
        assertThat(next.status()).isEqualTo("CONFIRMED");

        // Shares a night with both bookings: rejected.
        assertRejected(() -> bookingService.createBooking(request(hotelId, night(1), night(3))), "ROOM_UNAVAILABLE");
    }

    @Test
    void failedBookingDoesNotLeavePartialReservationsBehind() {
        Long hotelId = testData.createHotel(1, PRICE, night(0), 10);
        bookingService.createBooking(request(hotelId, night(1), night(2))); // only night 1 is now full

        // Nights 0, 1, 2: night 1 is full, so the whole booking fails...
        assertRejected(() -> bookingService.createBooking(request(hotelId, night(0), night(3))), "ROOM_UNAVAILABLE");

        // ...and nights 0 and 2 must still be free (the transaction rolled back their increments).
        assertThat(availableRooms(hotelId, night(0), night(1))).isEqualTo(1);
        assertThat(availableRooms(hotelId, night(2), night(3))).isEqualTo(1);
    }

    @Test
    void cancellingReleasesTheRoomAndCannotBeRepeated() {
        Long hotelId = testData.createHotel(1, PRICE, night(0), 10);
        BookingResponse booking = bookingService.createBooking(request(hotelId, night(0), night(2)));
        assertThat(availableRooms(hotelId, night(0), night(2))).isZero();

        BookingResponse cancelled = bookingService.cancelBooking(booking.bookingReference(), EMAIL);

        assertThat(cancelled.status()).isEqualTo("CANCELLED");
        assertThat(cancelled.cancellable()).isFalse();
        assertThat(availableRooms(hotelId, night(0), night(2))).isEqualTo(1);
        assertThat(bookingService.createBooking(request(hotelId, night(0), night(2))).status()).isEqualTo("CONFIRMED");
        assertRejected(() -> bookingService.cancelBooking(booking.bookingReference(), EMAIL), "ALREADY_CANCELLED");
    }

    @Test
    void lookupNeedsTheMatchingEmailButIgnoresCase() {
        Long hotelId = testData.createHotel(2, PRICE, night(0), 10);
        BookingResponse booking = bookingService.createBooking(request(hotelId, night(0), night(1)));

        assertRejected(() -> bookingService.findBooking(booking.bookingReference(), "someone.else@example.com"),
                "BOOKING_NOT_FOUND");

        BookingResponse found = bookingService.findBooking(
                booking.bookingReference().toLowerCase(), EMAIL.toUpperCase());
        assertThat(found.bookingReference()).isEqualTo(booking.bookingReference());
    }

    @Test
    void onlyOneOfSeveralSimultaneousBookingsGetsTheLastRoom() throws Exception {
        Long hotelId = testData.createHotel(1, PRICE, night(0), 10);
        int attempts = 5;
        ExecutorService pool = Executors.newFixedThreadPool(attempts);
        CountDownLatch ready = new CountDownLatch(attempts);
        CountDownLatch start = new CountDownLatch(1);

        List<Future<Boolean>> results = new ArrayList<>();
        for (int i = 0; i < attempts; i++) {
            results.add(pool.submit(() -> {
                ready.countDown();
                start.await(); // all threads fire at the same moment
                try {
                    bookingService.createBooking(request(hotelId, night(0), night(2)));
                    return true;
                } catch (RuntimeException e) {
                    return false;
                }
            }));
        }
        ready.await();
        start.countDown();

        int successes = 0;
        for (Future<Boolean> result : results) {
            if (result.get(30, TimeUnit.SECONDS)) {
                successes++;
            }
        }
        pool.shutdown();

        assertThat(successes).isEqualTo(1);
        assertThat(availableRooms(hotelId, night(0), night(2))).isZero();
    }

    // ---------- helpers ----------

    /** Nights start 10 days from today so they are always valid future dates. */
    private LocalDate night(int offset) {
        return testData.today().plusDays(10L + offset);
    }

    private static CreateBookingRequest request(Long hotelId, LocalDate checkIn, LocalDate checkOut) {
        return new CreateBookingRequest(hotelId, checkIn, checkOut, "Test Guest", EMAIL);
    }

    private int availableRooms(Long hotelId, LocalDate checkIn, LocalDate checkOut) {
        return hotelService.getHotel(hotelId, checkIn, checkOut).availability().availableRooms();
    }

    private static void assertRejected(ThrowingCallable call, String expectedCode) {
        assertThatThrownBy(call)
                .isInstanceOf(ApiException.class)
                .extracting("code")
                .isEqualTo(expectedCode);
    }
}
