package com.marksandspencer.extractor.domain.persistence;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.util.Arrays.stream;

public class LocationTimesFactory {

    public static LocationTimes locationTimes(String locationId, OperationalTimesSchedule tradingHours) {
        return new LocationTimes(locationId, tradingHours);
    }

    public static OperationalTimesSchedule tradingHours(Instant lastUpdatedSource, String messageId, WeeklySchedule base, WeeklyScheduleExceptionLocation... exceptions) {
        return new OperationalTimesSchedule(lastUpdatedSource, messageId, base, asNoNullsList(exceptions));
    }

    public static Instant lastUpdatedSource(String lastUpdatedSource) {
        return Instant.parse(lastUpdatedSource);
    }

    public static WeeklySchedule base(ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {
        return new WeeklySchedule(sunday, monday, tuesday, wednesday, thursday, friday, saturday);
    }

    public static WeeklyScheduleExceptionLocation exception(LocalDate validFrom, LocalDate validTo, ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {
        return new WeeklyScheduleExceptionLocation(validFrom, validTo, new WeeklySchedule(sunday, monday, tuesday, wednesday, thursday, friday, saturday));
    }

    public static LocalDate validFrom(String validFrom) {
        return nullOrParseDate(validFrom);
    }

    public static LocalDate validTo(String validTo) {
        return nullOrParseDate(validTo);
    }

    public static ScheduleTimes sunday(String from, String to) {
        return scheduleTimes(from, to);
    }

    public static ScheduleTimes monday(String from, String to) {
        return scheduleTimes(from, to);
    }

    public static ScheduleTimes tuesday(String from, String to) {
        return scheduleTimes(from, to);
    }

    public static ScheduleTimes wednesday(String from, String to) {
        return scheduleTimes(from, to);
    }

    public static ScheduleTimes thursday(String from, String to) {
        return scheduleTimes(from, to);
    }

    public static ScheduleTimes friday(String from, String to) {
        return scheduleTimes(from, to);
    }

    public static ScheduleTimes saturday(String from, String to) {
        return scheduleTimes(from, to);
    }

    private static ScheduleTimes scheduleTimes(String from, String to) {
        return new ScheduleTimes(nullOrParseTime(from), nullOrParseTime(to));
    }

    private static <T> List<T> asNoNullsList(T... elements) {
        if (elements == null) {
            return null;
        }

        List<T> list = stream(elements).filter(Objects::nonNull).collect(Collectors.toList());

        return list.size() != 0 ? list : null;
    }

    private static LocalTime nullOrParseTime(String localTime) {
        return localTime != null ? LocalTime.parse(localTime) : null;
    }

    private static LocalDate nullOrParseDate(String localDate) {
        return localDate != null ? LocalDate.parse(localDate) : null;
    }

}
