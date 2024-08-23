package com.marksandspencer.stack.domain.times;

import com.fasterxml.jackson.annotation.JsonInclude;

public class WeeklyScheduleForExceptionTest extends WeeklyScheduleTest {

    public WeeklyScheduleForExceptionTest() {
        super();
    }

    public WeeklyScheduleForExceptionTest(final ScheduleTimesTest sunday, final ScheduleTimesTest monday, final ScheduleTimesTest tuesday, final ScheduleTimesTest wednesday, final ScheduleTimesTest thursday, final ScheduleTimesTest friday, final ScheduleTimesTest saturday) {
        super(nullIfNoTimeSet(sunday), nullIfNoTimeSet(monday), nullIfNoTimeSet(tuesday), nullIfNoTimeSet(wednesday), nullIfNoTimeSet(thursday), nullIfNoTimeSet(friday), nullIfNoTimeSet(saturday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimesTest getSunday() {
        return super.getSunday();
    }

    @Override
    public void setSunday(final ScheduleTimesTest sunday) {
        super.setSunday(nullIfNoTimeSet(sunday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimesTest getMonday() {
        return super.getMonday();
    }

    @Override
    public void setMonday(final ScheduleTimesTest monday) {
        super.setMonday(nullIfNoTimeSet(monday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimesTest getTuesday() {
        return super.getTuesday();
    }

    @Override
    public void setTuesday(final ScheduleTimesTest tuesday) {
        super.setTuesday(nullIfNoTimeSet(tuesday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimesTest getWednesday() {
        return super.getWednesday();
    }

    @Override
    public void setWednesday(final ScheduleTimesTest wednesday) {
        super.setWednesday(nullIfNoTimeSet(wednesday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimesTest getThursday() {
        return super.getThursday();
    }

    @Override
    public void setThursday(final ScheduleTimesTest thursday) {
        super.setThursday(nullIfNoTimeSet(thursday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimesTest getFriday() {
        return super.getFriday();
    }

    @Override
    public void setFriday(final ScheduleTimesTest friday) {
        super.setFriday(nullIfNoTimeSet(friday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimesTest getSaturday() {
        return super.getSaturday();
    }

    @Override
    public void setSaturday(final ScheduleTimesTest saturday) {
        super.setSaturday(nullIfNoTimeSet(saturday));
    }

    private static ScheduleTimesTest nullIfNoTimeSet(ScheduleTimesTest scheduleTimesTest) {
        return isAnyTimeSet(scheduleTimesTest) ? scheduleTimesTest : null;
    }

    private static boolean isAnyTimeSet(ScheduleTimesTest scheduleTimesTest) {
        return scheduleTimesTest != null && (scheduleTimesTest.getStart() != null || scheduleTimesTest.getEnd() != null);
    }

}
