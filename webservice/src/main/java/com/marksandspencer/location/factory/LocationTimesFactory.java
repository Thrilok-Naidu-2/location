package com.marksandspencer.location.factory;


import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.domain.location.times.OperationalTimesSchedule;
import com.marksandspencer.location.domain.location.times.ScheduleTimes;
import com.marksandspencer.location.domain.location.times.WeeklySchedule;
import com.marksandspencer.location.domain.location.times.WeeklyScheduleException;
import com.marksandspencer.location.domain.location.times.WeeklyScheduleForException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class LocationTimesFactory {

    public static final String DEFAULT_LOCATION_ID = "5012068013798";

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

    /**
     * Create a mock list of locationTimes without time information.
     * @return @link LocationTimes}
     */
    public static LocationTimes getLocationTimesWithoutTimeInfo() {
        LocationTimes locationTimes = new LocationTimes();
        locationTimes.setLocationId(DEFAULT_LOCATION_ID);
        OperationalTimesSchedule operationalTimesSchedule = new OperationalTimesSchedule();
        WeeklySchedule weeklySchedule = new WeeklySchedule();
        ScheduleTimes scheduleTimes = new ScheduleTimes();
        scheduleTimes.setStart(null);
        scheduleTimes.setEnd(null);
        weeklySchedule.setSunday(null);
        weeklySchedule.setMonday(null);
        weeklySchedule.setTuesday(null);
        weeklySchedule.setWednesday(null);
        weeklySchedule.setThursday(null);
        weeklySchedule.setFriday(null);
        weeklySchedule.setSaturday(null);
        WeeklyScheduleForException weeklyScheduleForException = new WeeklyScheduleForException();
        weeklyScheduleForException.setSunday(null);
        weeklyScheduleForException.setMonday(null);
        weeklyScheduleForException.setTuesday(null);
        weeklyScheduleForException.setWednesday(null);
        weeklyScheduleForException.setThursday(null);
        weeklyScheduleForException.setFriday(null);
        weeklyScheduleForException.setSaturday(null);

        WeeklyScheduleException weeklyScheduleException = new WeeklyScheduleException();
        weeklyScheduleException.setValidFrom(null);
        weeklyScheduleException.setValidTo(null);
        weeklyScheduleException.setException(null);
        List<WeeklyScheduleException> weeklyScheduleExceptionList = new ArrayList<>();
        weeklyScheduleExceptionList.add(weeklyScheduleException);
        operationalTimesSchedule.setBase(weeklySchedule);
        operationalTimesSchedule.setExceptions(weeklyScheduleExceptionList);
        locationTimes.setTradingHours(operationalTimesSchedule);
        return locationTimes;
    }

    private static LocalDate getFormattedDate() {
        return LocalDate.now();
    }

    private static LocalTime getFormattedTime() {

        return LocalTime.of(10, 30, 00) ;
    }


}
