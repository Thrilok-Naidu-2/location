package com.marksandspencer.helper.location;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAccessor;

public class DataReconciliationHelper {

    DataReconciliationHelper() {
    }

    public static Instant getInstantForDateTime(String dateTime, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        TemporalAccessor temporalAccessor = formatter.parse(dateTime);
        LocalDateTime localDateTime = LocalDateTime.from(temporalAccessor);
        return localDateTime.toInstant(ZoneOffset.UTC);
    }

    public static Instant getRoundedInstantForDateTime(String dateTime, String pattern, LocalTime localTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);

        TemporalAccessor temporalAccessor = formatter.parse(dateTime);
        LocalDateTime localDateTime = LocalDateTime.from(temporalAccessor);
        return localDateTime.with(localTime).truncatedTo(ChronoUnit.SECONDS).toInstant(ZoneOffset.UTC);
    }

    public static long getLongForString(String string) {
        if (string != null && !string.isEmpty()) {
            return Long.parseLong(string);
        }
        return 0L;
    }
}
