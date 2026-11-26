package com.taquee.hotelbooking.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.taquee.hotelbooking.support.TestDataFactory;

/** Checks the HTTP layer: status codes and the consistent error format. */
@SpringBootTest
class BookingApiTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TestDataFactory testData;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void invalidGuestDetailsReturn400WithFieldErrors() throws Exception {
        mockMvc.perform(post("/api/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(1L, night(0), night(2), "", "not-an-email")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.guestName").exists())
                .andExpect(jsonPath("$.fieldErrors.guestEmail").exists());
    }

    @Test
    void pastCheckInReturns400WithErrorCode() throws Exception {
        Long hotelId = testData.createHotel(1, new BigDecimal("1000.00"), night(0), 5);

        mockMvc.perform(get("/api/hotels/{id}", hotelId)
                        .param("checkIn", "2020-01-01")
                        .param("checkOut", "2020-01-03"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("CHECK_IN_IN_PAST"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void wrongDateFormatReturns400() throws Exception {
        mockMvc.perform(get("/api/hotels")
                        .param("checkIn", "10-12-2026")
                        .param("checkOut", "12-12-2026"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"));
    }

    @Test
    void bookingASoldOutRoomReturns409() throws Exception {
        Long hotelId = testData.createHotel(1, new BigDecimal("1000.00"), night(0), 5);
        String body = bookingJson(hotelId, night(0), night(2), "Test Guest", "guest@example.com");

        mockMvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(2000.00));

        mockMvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ROOM_UNAVAILABLE"));
    }

    @Test
    void soldOutStaySuggestsNearestFreeDates() throws Exception {
        // Inventory exists for nights 0-4 only; book nights 0-1 so the requested stay is sold out.
        Long hotelId = testData.createHotel(1, new BigDecimal("1000.00"), night(0), 5);
        mockMvc.perform(post("/api/bookings").contentType(MediaType.APPLICATION_JSON)
                        .content(bookingJson(hotelId, night(0), night(2), "Test Guest", "guest@example.com")))
                .andExpect(status().isCreated());

        // -1 has no inventory, +1 overlaps night 1, so the closest free 2-night stay starts at night 2.
        mockMvc.perform(get("/api/hotels/{id}/alternatives", hotelId)
                        .param("checkIn", night(0).toString())
                        .param("checkOut", night(2).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nights").value(2))
                .andExpect(jsonPath("$.otherDates[0].offsetDays").value(2))
                .andExpect(jsonPath("$.otherDates[0].checkIn").value(night(2).toString()))
                .andExpect(jsonPath("$.otherDates[0].totalAmount").value(2000.00));
    }

    @Test
    void unknownBookingReturns404() throws Exception {
        mockMvc.perform(post("/api/bookings/lookup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"reference\":\"HB-NOTREAL1\",\"email\":\"guest@example.com\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("BOOKING_NOT_FOUND"));
    }

    private LocalDate night(int offset) {
        return testData.today().plusDays(10L + offset);
    }

    private static String bookingJson(Long hotelId, LocalDate checkIn, LocalDate checkOut,
                                      String name, String email) {
        return """
                {"hotelId": %d, "checkIn": "%s", "checkOut": "%s", "guestName": "%s", "guestEmail": "%s"}
                """.formatted(hotelId, checkIn, checkOut, name, email);
    }
}
