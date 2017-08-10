package com.marksandspencer.helper.location;

import org.apache.commons.lang.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Created by c2072347 on 09/08/2017.
 */
public class DateParserUtils {

    public static LocalDate formatDate(final String dateString) {
        if (StringUtils.equals(dateString, "00000000")) {
            return null;
        } else {
            try {
                return LocalDate.parse(dateString, DateTimeFormatter.BASIC_ISO_DATE);
            } catch (DateTimeParseException parseException) {
                return null;
            }
        }
    }

    public static Instant formatDateTime(final String dateTimeString) {
        if (StringUtils.equals(dateTimeString, "00000000")) {
            return null;
        } else {
            try {
                final LocalDateTime localDateTime = LocalDateTime.parse(dateTimeString, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                return localDateTime.toInstant(ZoneOffset.UTC);
            } catch (DateTimeParseException parseException) {
                return null;
            } catch (Exception exception) {
                return null;
            }
        }
    }

}

