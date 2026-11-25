package com.taquee.hotelbooking.dto;

import java.time.Instant;
import java.util.Map;

/** The single error shape returned by every endpoint. */
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String code,
        String message,
        String path,
        Map<String, String> fieldErrors) {
}
