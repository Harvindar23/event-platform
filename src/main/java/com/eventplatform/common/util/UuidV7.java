package com.eventplatform.common.util;

import java.security.SecureRandom;
import java.util.UUID;

public final class UuidV7 {

    private static final SecureRandom RANDOM = new SecureRandom();

    private UuidV7() {
    }

    public static UUID generate() {
        long timestamp = System.currentTimeMillis();
        long randomA = RANDOM.nextInt() & 0x0FFFL;
        long randomB = RANDOM.nextLong();
        long mostSignificant = (timestamp << 16) | 0x7000L | randomA;
        long leastSignificant = (randomB & 0x3FFFFFFFFFFFFFFFL) | 0x8000000000000000L;
        return new UUID(mostSignificant, leastSignificant);
    }
}
