package com.marksandspencer.stack.domain.times;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public class WeeklyScheduleTest {

    private ScheduleTimesTest sunday;

    private ScheduleTimesTest monday;

    private ScheduleTimesTest tuesday;

    private ScheduleTimesTest wednesday;

    private ScheduleTimesTest thursday;

    private ScheduleTimesTest friday;

    private ScheduleTimesTest saturday;

    public WeeklyScheduleTest() {
    }

    public WeeklyScheduleTest(final ScheduleTimesTest sunday, final ScheduleTimesTest monday, final ScheduleTimesTest tuesday, final ScheduleTimesTest wednesday, final ScheduleTimesTest thursday, final ScheduleTimesTest friday, final ScheduleTimesTest saturday) {
        this.sunday = sunday;
        this.monday = monday;
        this.tuesday = tuesday;
        this.wednesday = wednesday;
        this.thursday = thursday;
        this.friday = friday;
        this.saturday = saturday;
    }

    public ScheduleTimesTest getSunday() {
        return sunday;
    }

    public void setSunday(final ScheduleTimesTest sunday) {
        this.sunday = sunday;
    }

    public ScheduleTimesTest getMonday() {
        return monday;
    }

    public void setMonday(final ScheduleTimesTest monday) {
        this.monday = monday;
    }

    public ScheduleTimesTest getTuesday() {
        return tuesday;
    }

    public void setTuesday(final ScheduleTimesTest tuesday) {
        this.tuesday = tuesday;
    }

    public ScheduleTimesTest getWednesday() {
        return wednesday;
    }

    public void setWednesday(final ScheduleTimesTest wednesday) {
        this.wednesday = wednesday;
    }

    public ScheduleTimesTest getThursday() {
        return thursday;
    }

    public void setThursday(final ScheduleTimesTest thursday) {
        this.thursday = thursday;
    }

    public ScheduleTimesTest getFriday() {
        return friday;
    }

    public void setFriday(final ScheduleTimesTest friday) {
        this.friday = friday;
    }

    public ScheduleTimesTest getSaturday() {
        return saturday;
    }

    public void setSaturday(final ScheduleTimesTest saturday) {
        this.saturday = saturday;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final WeeklyScheduleTest that = (WeeklyScheduleTest) o;

        return new EqualsBuilder()
                .append(sunday, that.sunday)
                .append(monday, that.monday)
                .append(tuesday, that.tuesday)
                .append(wednesday, that.wednesday)
                .append(thursday, that.thursday)
                .append(friday, that.friday)
                .append(saturday, that.saturday)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(sunday)
                .append(monday)
                .append(tuesday)
                .append(wednesday)
                .append(thursday)
                .append(friday)
                .append(saturday)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("sunday", sunday)
                .append("monday", monday)
                .append("tuesday", tuesday)
                .append("wednesday", wednesday)
                .append("thursday", thursday)
                .append("friday", friday)
                .append("saturday", saturday)
                .toString();
    }
}
