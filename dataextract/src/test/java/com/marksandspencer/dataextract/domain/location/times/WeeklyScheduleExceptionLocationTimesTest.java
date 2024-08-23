package com.marksandspencer.dataextract.domain.location.times;

import org.junit.jupiter.api.Test;

import static java.time.LocalTime.now;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class WeeklyScheduleExceptionLocationTimesTest {

    @Test
    public void weeklyScheduleIsSetToNullIfNull_constructor() {

        WeeklyScheduleForExceptionLocationTimes setWeeklySchedule = getWeeklyScheduleAfterSetViaConstructor(null);

        assertNull(setWeeklySchedule);
    }

    @Test
    public void weeklyScheduleIsSetToNullIfNull_setter() {

        WeeklyScheduleForExceptionLocationTimes setWeeklySchedule = getWeeklyScheduleAfterSetViaSetter(null);

        assertNull(setWeeklySchedule);
    }

    @Test
    public void weeklyScheduleIsSetToNullIfNoDaySet_constructor() {

        WeeklyScheduleForExceptionLocationTimes weeklySchedule = new WeeklyScheduleForExceptionLocationTimes(null, null, null, null, null, null, null);

        WeeklyScheduleForExceptionLocationTimes setWeeklySchedule = getWeeklyScheduleAfterSetViaConstructor(weeklySchedule);

        assertNull(setWeeklySchedule);
    }

    @Test
    public void weeklyScheduleIsSetToNullIfNoDaySet_setter() {
        WeeklyScheduleForExceptionLocationTimes weeklySchedule = new WeeklyScheduleForExceptionLocationTimes(null, null, null, null, null, null, null);

        WeeklyScheduleForExceptionLocationTimes setWeeklySchedule = getWeeklyScheduleAfterSetViaSetter(weeklySchedule);

        assertNull(setWeeklySchedule);
    }

    @Test
    public void weeklyScheduleIsNotSetToNullIfAnyDaySet_constructor() {
        ScheduleTimes scheduleTimes = new ScheduleTimes(now(), now());

        weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForExceptionLocationTimes(scheduleTimes, null, null, null, null, null, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForExceptionLocationTimes(null, scheduleTimes, null, null, null, null, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForExceptionLocationTimes(null, null, scheduleTimes, null, null, null, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForExceptionLocationTimes(null, null, null, scheduleTimes, null, null, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForExceptionLocationTimes(null, null, null, null, scheduleTimes, null, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForExceptionLocationTimes(null, null, null, null, null, scheduleTimes, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForExceptionLocationTimes(null, null, null, null, null, null, scheduleTimes));
    }

    @Test
    public void weeklyScheduleIsNotSetToNullIfAnyDaySet_setter() {
        ScheduleTimes scheduleTimes = new ScheduleTimes(now(), now());

        weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForExceptionLocationTimes(scheduleTimes, null, null, null, null, null, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForExceptionLocationTimes(null, scheduleTimes, null, null, null, null, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForExceptionLocationTimes(null, null, scheduleTimes, null, null, null, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForExceptionLocationTimes(null, null, null, scheduleTimes, null, null, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForExceptionLocationTimes(null, null, null, null, scheduleTimes, null, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForExceptionLocationTimes(null, null, null, null, null, scheduleTimes, null));
        weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForExceptionLocationTimes(null, null, null, null, null, null, scheduleTimes));
    }

    private void weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(WeeklyScheduleForExceptionLocationTimes weeklySchedule) {
        WeeklyScheduleForExceptionLocationTimes setWeeklySchedule = getWeeklyScheduleAfterSetViaConstructor(weeklySchedule);
        assertNotNull(setWeeklySchedule);
    }

    private WeeklyScheduleForExceptionLocationTimes getWeeklyScheduleAfterSetViaConstructor(WeeklyScheduleForExceptionLocationTimes weeklySchedule) {

        WeeklyScheduleExceptionLocationTimes weeklyScheduleExceptionLocationTimes = new WeeklyScheduleExceptionLocationTimes(null, null, weeklySchedule);

        return weeklyScheduleExceptionLocationTimes.getException();
    }

    private void weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(WeeklyScheduleForExceptionLocationTimes weeklySchedule) {
        WeeklyScheduleForExceptionLocationTimes setWeeklySchedule = getWeeklyScheduleAfterSetViaSetter(weeklySchedule);
        assertNotNull(setWeeklySchedule);
    }

    private WeeklyScheduleForExceptionLocationTimes getWeeklyScheduleAfterSetViaSetter(WeeklyScheduleForExceptionLocationTimes weeklySchedule) {

        WeeklyScheduleExceptionLocationTimes weeklyScheduleExceptionLocationTimes = new WeeklyScheduleExceptionLocationTimes();

        weeklyScheduleExceptionLocationTimes.setException(weeklySchedule);

        return weeklyScheduleExceptionLocationTimes.getException();
    }

}