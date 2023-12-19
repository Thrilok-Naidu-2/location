package com.marksandspencer.extractor.parser.utils;

import com.marksandspencer.extractor.exception.ParserException;

public class LongitudeUtils {
    private static final int UNFORMATTED_DEGREES_INDEX_START = 0;

    private static final int UNFORMATTED_DEGREES_INDEX_END = 3;

    private static final int UNFORMATTED_MINUTES_INDEX_START = 3;

    private static final int UNFORMATTED_MINUTES_INDEX_END = 5;

    private static final int UNFORMATTED_SECONDS_INDEX_START = 5;

    private static final String DECIMAL_POINT = ".";

    private static final String FORMAT = "\\d{7,15}[EW]";

    LongitudeUtils() {
    }

    public static String format(final String unformatted) {
        // example value=0003723W, we want to store as DDD.MM.SS.X
        String formatted = null;
        if (unformatted != null) {
            if (isValidLongitude(unformatted)) {
                final String degrees = getDegrees(unformatted);
                final String minutes = getMinutes(unformatted);
                final String seconds = getSeconds(unformatted);
                final String direction = getDirection(unformatted);
                formatted = degrees + DECIMAL_POINT + minutes + DECIMAL_POINT + seconds + DECIMAL_POINT + direction;
            } else {
                throw new ParserException("Longitude " + unformatted + " is invalid and cannot be parsed.");
            }
        }
        return formatted;
    }

    private static String getDegrees(final String unformatted) {
        return unformatted.substring(UNFORMATTED_DEGREES_INDEX_START, UNFORMATTED_DEGREES_INDEX_END);
    }

    private static String getMinutes(final String unformatted) {
        return unformatted.substring(UNFORMATTED_MINUTES_INDEX_START, UNFORMATTED_MINUTES_INDEX_END);
    }

    private static String getSeconds(final String unformatted) {
        return unformatted.substring(UNFORMATTED_SECONDS_INDEX_START, unformatted.length() - 1);
    }

    private static String getDirection(final String unformatted) {
        return unformatted.substring(unformatted.length() - 1);
    }

    private static boolean isValidLongitude(final String longitude) {
        return longitude.matches(FORMAT);
    }
}
