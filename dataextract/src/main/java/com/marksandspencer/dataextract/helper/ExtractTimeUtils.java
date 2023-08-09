package com.marksandspencer.dataextract.helper;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.apache.commons.lang3.Validate.notNull;

public class ExtractTimeUtils {

    private final int extractInterval;

    private final int estimatedTimeToCreateInSec;

    private final ChronoUnit extractIntervalUnit;

    private static final ChronoUnit DEFAULT_EXPIRY_TIME_UNIT = ChronoUnit.HOURS;

    public ExtractTimeUtils(int extractInterval, int estimatedTimeToCreateInSec) {
        this(extractInterval, estimatedTimeToCreateInSec, DEFAULT_EXPIRY_TIME_UNIT);
    }

    public ExtractTimeUtils(final int extractInterval, final int estimatedTimeToCreateInSec, final ChronoUnit extractIntervalUnit) {
        this.extractInterval = extractInterval;
        this.extractIntervalUnit = extractIntervalUnit;
        this.estimatedTimeToCreateInSec = estimatedTimeToCreateInSec;
    }

    public Instant getCurrentTime() {
        return Instant.now().truncatedTo(ChronoUnit.MILLIS);
    }

    public Instant getExpectedTime(Instant startedAt) {
        if (startedAt == null) {
            return null;
        }

        return startedAt.plus(estimatedTimeToCreateInSec, ChronoUnit.SECONDS);
    }

    public Instant getExpiryTime(Instant createdAt) {
        if (createdAt == null) {
            return null;
        }

        return createdAt.plus(extractInterval, extractIntervalUnit);
    }

    public boolean hasExpired(Instant extractTime) {
        notNull(extractTime, "extractTime must not be null");

        Instant currentTime = getCurrentTime();

        return extractIntervalUnit.between(extractTime, currentTime) >= extractInterval;
    }

    public static ChronoUnit getExtractIntervalUnit(final String extractIntervalUnit) {
        return ChronoUnit.valueOf(extractIntervalUnit);
    }
}