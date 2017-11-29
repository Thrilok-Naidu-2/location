package com.marksandspencer.helper.location;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

//TODO would be good to move to common utils
public class LocalTimeUtils {

    private static final String TIME_FORMAT_WITH_SECONDS = "HHmmss";

    private static final String TIME_FORMAT_WITHOUT_SECONDS = "HHmm";

    public static LocalTime parseLocalTime(String timeString) {
        if (timeString == null) {
            return null;
        }

        if (timeString.length() == TIME_FORMAT_WITH_SECONDS.length()) {
            return LocalTime.parse(timeString, DateTimeFormatter.ofPattern(TIME_FORMAT_WITH_SECONDS));
        }

        if (timeString.length() == TIME_FORMAT_WITHOUT_SECONDS.length()) {
            return LocalTime.parse(timeString, DateTimeFormatter.ofPattern(TIME_FORMAT_WITHOUT_SECONDS));
        }

        return LocalTime.parse(timeString, DateTimeFormatter.ISO_LOCAL_TIME);
    }
}

