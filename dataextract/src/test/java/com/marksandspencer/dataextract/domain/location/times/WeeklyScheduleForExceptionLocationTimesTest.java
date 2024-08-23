package com.marksandspencer.dataextract.domain.location.times;

import org.junit.jupiter.api.Test;

import static java.time.LocalTime.now;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class WeeklyScheduleForExceptionLocationTimesTest {

    @Test
    public void dayIsSetToNullIfNull_constructor() {
        assertDaysAreNullIfSetViaConstructorTo(null, null, null, null, null, null, null);
    }

    @Test
    public void dayIsSetToNullIfNull_setter() {
        assertDaysAreNullIfSetViaSetterTo(null, null, null, null, null, null, null);
    }

    @Test
    public void dayIsSetToNullIfAllTimesAreNull_constructor() {
        ScheduleTimes unsetTimes = new ScheduleTimes(null, null);
        assertDaysAreNullIfSetViaConstructorTo(unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes);
    }

    @Test
    public void dayIsSetToNullIfAllTimesAreNull_setter() {
        ScheduleTimes unsetTimes = new ScheduleTimes(null, null);
        assertDaysAreNullIfSetViaSetterTo(unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes);
    }

    @Test
    public void dayIsNotSetToNullIfStartIsNotNull_constructor() {
        ScheduleTimes unsetTimes = new ScheduleTimes(now(), null);
        assertDaysAreNotNullIfSetViaConstructorTo(unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes);
    }

    @Test
    public void dayIsNotSetToNullIfStartIsNotNull_setter() {
        ScheduleTimes unsetTimes = new ScheduleTimes(now(), null);
        assertDaysAreNotNullIfSetViaSetterTo(unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes);
    }

    @Test
    public void dayIsNotSetToNullIfEndIsNotNull_constructor() {
        ScheduleTimes unsetTimes = new ScheduleTimes(null, now());
        assertDaysAreNotNullIfSetViaConstructorTo(unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes);
    }

    @Test
    public void dayIsNotSetToNullIfEndIsNotNull_setter() {
        ScheduleTimes unsetTimes = new ScheduleTimes(null, now());
        assertDaysAreNotNullIfSetViaSetterTo(unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes, unsetTimes);
    }

    private void assertDaysAreNullIfSetViaConstructorTo(ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {
        WeeklyScheduleForExceptionLocationTimes weeklySchedule = new WeeklyScheduleForExceptionLocationTimes(sunday, monday, tuesday, wednesday, thursday, friday, saturday);

        assertNull(weeklySchedule.getSunday());
        assertNull(weeklySchedule.getMonday());
        assertNull(weeklySchedule.getTuesday());
        assertNull(weeklySchedule.getWednesday());
        assertNull(weeklySchedule.getThursday());
        assertNull(weeklySchedule.getFriday());
        assertNull(weeklySchedule.getSaturday());
    }

    private void assertDaysAreNotNullIfSetViaConstructorTo(ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {
        WeeklyScheduleForExceptionLocationTimes weeklySchedule = new WeeklyScheduleForExceptionLocationTimes(sunday, monday, tuesday, wednesday, thursday, friday, saturday);

        assertNotNull(weeklySchedule.getSunday());
        assertNotNull(weeklySchedule.getMonday());
        assertNotNull(weeklySchedule.getTuesday());
        assertNotNull(weeklySchedule.getWednesday());
        assertNotNull(weeklySchedule.getThursday());
        assertNotNull(weeklySchedule.getFriday());
        assertNotNull(weeklySchedule.getSaturday());
    }

    private void assertDaysAreNullIfSetViaSetterTo(ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {
        WeeklyScheduleForExceptionLocationTimes weeklySchedule = getWeeklyScheduleWithDaysSetTo(sunday, monday, tuesday, wednesday, thursday, friday, saturday);

        assertNull(weeklySchedule.getSunday());
        assertNull(weeklySchedule.getMonday());
        assertNull(weeklySchedule.getTuesday());
        assertNull(weeklySchedule.getWednesday());
        assertNull(weeklySchedule.getThursday());
        assertNull(weeklySchedule.getFriday());
        assertNull(weeklySchedule.getSaturday());
    }

    private void assertDaysAreNotNullIfSetViaSetterTo(ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {
        WeeklyScheduleForExceptionLocationTimes weeklySchedule = getWeeklyScheduleWithDaysSetTo(sunday, monday, tuesday, wednesday, thursday, friday, saturday);

        assertNotNull(weeklySchedule.getSunday());
        assertNotNull(weeklySchedule.getMonday());
        assertNotNull(weeklySchedule.getTuesday());
        assertNotNull(weeklySchedule.getWednesday());
        assertNotNull(weeklySchedule.getThursday());
        assertNotNull(weeklySchedule.getFriday());
        assertNotNull(weeklySchedule.getSaturday());
    }

    private WeeklyScheduleForExceptionLocationTimes getWeeklyScheduleWithDaysSetTo(ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {

        WeeklyScheduleForExceptionLocationTimes weeklySchedule = new WeeklyScheduleForExceptionLocationTimes();

        weeklySchedule.setSunday(sunday);
        weeklySchedule.setMonday(monday);
        weeklySchedule.setTuesday(tuesday);
        weeklySchedule.setWednesday(wednesday);
        weeklySchedule.setThursday(thursday);
        weeklySchedule.setFriday(friday);
        weeklySchedule.setSaturday(saturday);

        return weeklySchedule;
    }

}