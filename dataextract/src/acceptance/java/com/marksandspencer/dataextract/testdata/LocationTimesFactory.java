package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.location.times.LocationTimes;
import com.marksandspencer.dataextract.domain.location.times.OperationalTimesSchedule;
import com.marksandspencer.dataextract.domain.location.times.ScheduleTimes;
import com.marksandspencer.dataextract.domain.location.times.WeeklySchedule;
import com.marksandspencer.dataextract.domain.location.times.WeeklyScheduleExceptionLocationTimes;
import com.marksandspencer.dataextract.domain.location.times.WeeklyScheduleForExceptionLocationTimes;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.util.Arrays.stream;

public class LocationTimesFactory {

    LocationTimesFactory() {
    }

    public static LocationTimes locationTimes(String locationId, OperationalTimesSchedule tradingHours) {
        return new LocationTimes(locationId, tradingHours);
    }

    public static OperationalTimesSchedule tradingHours(Instant lastUpdated, WeeklySchedule base, WeeklyScheduleExceptionLocationTimes... exceptions) {
        return new OperationalTimesSchedule(lastUpdated, base, asNoNullsList(exceptions));
    }

    public static Instant lastUpdated(String lastUpdated) {
        return Instant.parse(lastUpdated);
    }

    public static WeeklySchedule base(ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {
        return new WeeklySchedule(sunday, monday, tuesday, wednesday, thursday, friday, saturday);
    }

    public static WeeklyScheduleExceptionLocationTimes exception(LocalDate validFrom, LocalDate validTo, List<ScheduleTimes> scheduleTimes) {
        return new WeeklyScheduleExceptionLocationTimes(validFrom, validTo, new WeeklyScheduleForExceptionLocationTimes(scheduleTimes.get(0), scheduleTimes.get(1), scheduleTimes.get(2), scheduleTimes.get(3), scheduleTimes.get(4), scheduleTimes.get(5), scheduleTimes.get(6)));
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
