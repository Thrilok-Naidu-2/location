package com.marksandspencer.dataextract.domain.location.times;

import org.junit.jupiter.api.Test;

import static java.time.Instant.now;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class LocationTimesTest {

    @Test
    public void tradingHoursIsSetToNullIfNull_constructor() {

        OperationalTimesSchedule setTradingHours = getTradingHoursAfterSetViaConstructor(null);

        assertNull(setTradingHours);
    }

    @Test
    public void tradingHoursIsSetToNullIfNull_setter() {

        OperationalTimesSchedule setTradingHours = getTradingHoursAfterSetViaSetter(null);

        assertNull(setTradingHours);
    }

    @Test
    public void tradingHoursIsSetToNullIfNeitherBaseNorExceptionsAreSet_constructor() {

        OperationalTimesSchedule tradingHours = new OperationalTimesSchedule(now(), null, null);

        OperationalTimesSchedule setTradingHours = getTradingHoursAfterSetViaConstructor(tradingHours);

        assertNull(setTradingHours);
    }

    @Test
    public void tradingHoursIsSetToNullIfNeitherBaseNorExceptionsAreSet_setter() {

        OperationalTimesSchedule tradingHours = new OperationalTimesSchedule(now(), null, null);

        OperationalTimesSchedule setTradingHours = getTradingHoursAfterSetViaSetter(tradingHours);

        assertNull(setTradingHours);
    }

    @Test
    public void tradingHoursIsNotSetToNullIfBaseIsSet_constructor() {

        OperationalTimesSchedule tradingHours = new OperationalTimesSchedule(null, new WeeklySchedule(), null);

        OperationalTimesSchedule setTradingHours = getTradingHoursAfterSetViaConstructor(tradingHours);

        assertNotNull(setTradingHours);
    }

    @Test
    public void tradingHoursIsNotSetToNullIfBaseIsSet_setter() {

        OperationalTimesSchedule tradingHours = new OperationalTimesSchedule(null, new WeeklySchedule(), null);

        OperationalTimesSchedule setTradingHours = getTradingHoursAfterSetViaSetter(tradingHours);

        assertNotNull(setTradingHours);
    }

    @Test
    public void tradingHoursIsNotSetToNullIfExceptionIsSet_constructor() {

        OperationalTimesSchedule tradingHours = new OperationalTimesSchedule(null, null, asList(new WeeklyScheduleExceptionLocationTimes()));

        OperationalTimesSchedule setTradingHours = getTradingHoursAfterSetViaConstructor(tradingHours);

        assertNotNull(setTradingHours);
    }

    @Test
    public void tradingHoursIsNotSetToNullIfExceptionIsSet_setter() {

        OperationalTimesSchedule tradingHours = new OperationalTimesSchedule(null, new WeeklySchedule(), asList(new WeeklyScheduleExceptionLocationTimes()));

        OperationalTimesSchedule setTradingHours = getTradingHoursAfterSetViaSetter(tradingHours);

        assertNotNull(setTradingHours);
    }

    private OperationalTimesSchedule getTradingHoursAfterSetViaConstructor(OperationalTimesSchedule tradingHours) {
        LocationTimes locationTimes = new LocationTimes(null, tradingHours);

        return locationTimes.getTradingHours();
    }

    private OperationalTimesSchedule getTradingHoursAfterSetViaSetter(OperationalTimesSchedule tradingHours) {
        LocationTimes locationTimes = new LocationTimes();

        locationTimes.setTradingHours(tradingHours);

        return locationTimes.getTradingHours();
    }

}