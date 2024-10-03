package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.ScheduleTimes;
import com.marksandspencer.extractor.domain.WeeklySchedule;
import com.marksandspencer.extractor.domain.WeeklyScheduleExceptionLocationTimes;
import com.marksandspencer.extractor.domain.WeeklyScheduleForExceptionLocationTimes;
import com.marksandspencer.extractor.domain.event.LocationTimes;
import com.marksandspencer.extractor.domain.event.OperationalTimesSchedule;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class LocationTimesFactory {

    private static final String DEFAULT_LOCATION_ID = "5012068007865";

    private static final String DEFAULT_START_TIME = "09:00:00";

    private static final String DEFAULT_END_TIME = "09:00:00";

    private static final CharSequence DEFAULT_VALID_FROM = "2020-12-20";

    private static final CharSequence DEFAULT_VALID_TO = "2020-12-25";

    private static final String DEFAULT_MESSAGE_ID = "AGO8LhELHa2NI3F7x7TgrYOYxOxR";

    LocationTimesFactory() {
    }

    public static LocationTimes getLocationTimes() {

        final LocationTimes locationTimes = new LocationTimes();
        locationTimes.setLocationId(DEFAULT_LOCATION_ID);

        final OperationalTimesSchedule operationalTimesSchedule = new OperationalTimesSchedule();
        final WeeklySchedule base = new WeeklySchedule();
        final ScheduleTimes scheduleTimes = new ScheduleTimes();
        scheduleTimes.setStart(LocalTime.parse(DEFAULT_START_TIME));
        scheduleTimes.setEnd(LocalTime.parse(DEFAULT_END_TIME));
        base.setMonday(scheduleTimes);
        base.setTuesday(scheduleTimes);
        base.setWednesday(scheduleTimes);
        base.setThursday(scheduleTimes);
        base.setFriday(scheduleTimes);
        base.setSaturday(scheduleTimes);
        base.setSunday(scheduleTimes);
        operationalTimesSchedule.setBase(base);
        WeeklyScheduleExceptionLocationTimes weeklyScheduleExceptionLocationTimes = new WeeklyScheduleExceptionLocationTimes();
        weeklyScheduleExceptionLocationTimes.setValidFrom(LocalDate.parse(DEFAULT_VALID_FROM));
        weeklyScheduleExceptionLocationTimes.setValidTo(LocalDate.parse(DEFAULT_VALID_TO));
        WeeklyScheduleForExceptionLocationTimes weeklyScheduleForExceptionLocationTimes = new WeeklyScheduleForExceptionLocationTimes();
        weeklyScheduleForExceptionLocationTimes.setMonday(scheduleTimes);
        weeklyScheduleForExceptionLocationTimes.setTuesday(scheduleTimes);
        weeklyScheduleExceptionLocationTimes.setException(weeklyScheduleForExceptionLocationTimes);
        List<WeeklyScheduleExceptionLocationTimes> exceptions = new ArrayList<>();
        exceptions.add(weeklyScheduleExceptionLocationTimes);
        operationalTimesSchedule.setExceptions(exceptions);
        locationTimes.setTradingHours(operationalTimesSchedule);
        return locationTimes;

    }

    public static com.marksandspencer.extractor.domain.kafka.LocationTimes getFullDocument() {

        com.marksandspencer.extractor.domain.kafka.LocationTimes locationTimesRaw = new com.marksandspencer.extractor.domain.kafka.LocationTimes();
        LocationTimes locationTimes = getLocationTimes();
        locationTimesRaw.setLocationId(DEFAULT_LOCATION_ID);
        com.marksandspencer.extractor.domain.OperationalTimesSchedule tradingHours = new com.marksandspencer.extractor.domain.OperationalTimesSchedule();
        tradingHours.setBase(locationTimes.getTradingHours().getBase());
        tradingHours.setExceptions(locationTimes.getTradingHours().getExceptions());
        tradingHours.setMessageId(DEFAULT_MESSAGE_ID);
        locationTimesRaw.setTradingHours(tradingHours);
        return locationTimesRaw;

    }

}
