package com.taquee.hotelbooking.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * "Today" is always decided in the hotel's timezone (IST), not the server's.
 * Exposing a Clock bean also lets tests use a fixed date.
 */
@Configuration
public class ClockConfig {

    public static final ZoneId HOTEL_ZONE = ZoneId.of("Asia/Kolkata");

    @Bean
    public Clock clock() {
        return Clock.system(HOTEL_ZONE);
    }
}
