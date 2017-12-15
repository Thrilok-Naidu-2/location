package com.marksandspencer.location.testdata;


import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.domain.location.times.OperationalTimesSchedule;
import com.marksandspencer.location.domain.location.times.ScheduleTimes;
import com.marksandspencer.location.domain.location.times.WeeklySchedule;
import com.marksandspencer.location.domain.location.times.WeeklyScheduleException;
import com.marksandspencer.location.domain.location.times.WeeklyScheduleForException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.lang.String.valueOf;
import static java.util.Arrays.stream;

public class LocationTimesFactory {

    public static final String DEFAULT_LOCATION_ID = "5012068013798";

    private static final OperationalTimesSchedule NO_TRADING_HOURS = null;

    private static final long LOCATION_ID_BASE = 1000000004396L;

    public static OperationalTimesSchedule tradingHours(Instant lastUpdated, WeeklySchedule base, WeeklyScheduleException... exceptions) {
        return new OperationalTimesSchedule(lastUpdated, base, asNoNullsList(exceptions));
    }

    public static Instant lastUpdated(String lastUpdated) {
        return Instant.parse(lastUpdated);
    }

    public static WeeklySchedule base(ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {
        return new WeeklySchedule(sunday, monday, tuesday, wednesday, thursday, friday, saturday);
    }

    public static WeeklyScheduleException exception(LocalDate validFrom, LocalDate validTo, ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {
        return new WeeklyScheduleException(validFrom, validTo, new WeeklyScheduleForException(sunday, monday, tuesday, wednesday, thursday, friday, saturday));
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


    /**
     * Create a mock list of locationTimes.
     * @return @link LocationTimes}
     */
    public static LocationTimes getLocationTimes() {
        LocationTimes locationTimes = new LocationTimes();
        locationTimes.setLocationId(DEFAULT_LOCATION_ID);
        OperationalTimesSchedule operationalTimesSchedule = new OperationalTimesSchedule();
        WeeklySchedule weeklySchedule = new WeeklySchedule();
        ScheduleTimes scheduleTimes = new ScheduleTimes();
        scheduleTimes.setStart(getFormattedTime());
        scheduleTimes.setEnd(getFormattedTime());
        weeklySchedule.setSunday(scheduleTimes);
        weeklySchedule.setMonday(scheduleTimes);
        weeklySchedule.setTuesday(scheduleTimes);
        weeklySchedule.setWednesday(scheduleTimes);
        weeklySchedule.setThursday(scheduleTimes);
        weeklySchedule.setFriday(scheduleTimes);
        weeklySchedule.setSaturday(scheduleTimes);
        WeeklyScheduleForException weeklyScheduleForException = new WeeklyScheduleForException();
        weeklyScheduleForException.setSunday(scheduleTimes);
        weeklyScheduleForException.setMonday(scheduleTimes);
        weeklyScheduleForException.setTuesday(scheduleTimes);
        weeklyScheduleForException.setWednesday(scheduleTimes);
        weeklyScheduleForException.setThursday(scheduleTimes);
        weeklyScheduleForException.setFriday(scheduleTimes);
        weeklyScheduleForException.setSaturday(scheduleTimes);

        WeeklyScheduleException weeklyScheduleException = new WeeklyScheduleException();
        weeklyScheduleException.setValidFrom(getFormattedDate());
        weeklyScheduleException.setValidTo(getFormattedDate());
        weeklyScheduleException.setException(weeklyScheduleForException);
        List<WeeklyScheduleException> weeklyScheduleExceptionList = new ArrayList<>();
        weeklyScheduleExceptionList.add(weeklyScheduleException);
        operationalTimesSchedule.setBase(weeklySchedule);
        operationalTimesSchedule.setExceptions(weeklyScheduleExceptionList);
        locationTimes.setTradingHours(operationalTimesSchedule);
        return locationTimes;
    }

    public static LocationTimes locationTimes(String locationId, OperationalTimesSchedule tradingHours) {
        return new LocationTimes(locationId, tradingHours);
    }

    public static LocationTimes createLocationTimesWithNoTradingHours() {
        return locationTimes(DEFAULT_LOCATION_ID, NO_TRADING_HOURS);
    }

//    public static LocationTimes createLocationTimesWithEmptyTradingHours() {
//        OperationalTimesSchedule operationalTimesSchedule = new OperationalTimesSchedule();
//        return locationTimes(DEFAULT_LOCATION_ID, operationalTimesSchedule);
//    }
//
//    public static LocationTimes createLocationTimesWithEmptyTradingHours() {
//        OperationalTimesSchedule operationalTimesSchedule = new OperationalTimesSchedule();
//        return locationTimes(DEFAULT_LOCATION_ID, operationalTimesSchedule);
//    }

    /**
     * Create a mock list of locationTimes without time information.
     * @return @link LocationTimes}
     */
    public static LocationTimes getLocationTimesWithoutTimeInfo() {
        LocationTimes locationTimes = new LocationTimes();
        locationTimes.setLocationId(DEFAULT_LOCATION_ID);
        return locationTimes;
    }

    private static LocalDate getFormattedDate() {
        return LocalDate.now();
    }

    private static LocalTime getFormattedTime() {

        return LocalTime.of(10, 30, 00) ;
    }


    private static String locationId(int orderNumber) {
        return valueOf(LOCATION_ID_BASE + orderNumber);
    }


}