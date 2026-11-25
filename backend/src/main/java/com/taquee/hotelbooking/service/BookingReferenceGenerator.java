package com.taquee.hotelbooking.service;

import java.security.SecureRandom;

import org.springframework.stereotype.Component;

/**
 * Generates references like HB-7K2X9QMA. Characters that are easy to confuse
 * (0/O, 1/I) are left out so guests can read them over the phone.
 */
@Component
public class BookingReferenceGenerator {

    private static final char[] ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final int LENGTH = 8;
    private static final String PREFIX = "HB-";

    private final SecureRandom random = new SecureRandom();

    public String next() {
        StringBuilder sb = new StringBuilder(PREFIX);
        for (int i = 0; i < LENGTH; i++) {
            sb.append(ALPHABET[random.nextInt(ALPHABET.length)]);
        }
        return sb.toString();
    }
}
