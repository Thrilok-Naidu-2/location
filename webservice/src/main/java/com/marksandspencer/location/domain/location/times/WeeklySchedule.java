package com.marksandspencer.location.domain.location.times;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


@JsonPropertyOrder({
        "sunday",
        "monday",
        "tuesday",
        "wednesday",
        "thursday",
        "friday",
        "saturday"
        })
public class WeeklySchedule {

    @JsonProperty
    private ScheduleTimes sunday;

    @JsonProperty
    private ScheduleTimes monday;

    @JsonProperty
    private ScheduleTimes tuesday;

    @JsonProperty
    private ScheduleTimes wednesday;

    @JsonProperty
    private ScheduleTimes thursday;

    @JsonProperty
    private ScheduleTimes friday;

    @JsonProperty
    private ScheduleTimes saturday;

    public WeeklySchedule() {
    }

    public WeeklySchedule(final ScheduleTimes sunday, final ScheduleTimes monday, final ScheduleTimes tuesday, final ScheduleTimes wednesday, final ScheduleTimes thursday, final ScheduleTimes friday, final ScheduleTimes saturday) {
        this.sunday = sunday;
        this.monday = monday;
        this.tuesday = tuesday;
        this.wednesday = wednesday;
        this.thursday = thursday;
        this.friday = friday;
        this.saturday = saturday;
    }

    public ScheduleTimes getSunday() {
        return sunday;
    }

    public void setSunday(final ScheduleTimes sunday) {
        this.sunday = sunday;
    }

    public ScheduleTimes getMonday() {
        return monday;
    }

    public void setMonday(final ScheduleTimes monday) {
        this.monday = monday;
    }

    public ScheduleTimes getTuesday() {
        return tuesday;
    }

    public void setTuesday(final ScheduleTimes tuesday) {
        this.tuesday = tuesday;
    }

    public ScheduleTimes getWednesday() {
        return wednesday;
    }

    public void setWednesday(final ScheduleTimes wednesday) {
        this.wednesday = wednesday;
    }

    public ScheduleTimes getThursday() {
        return thursday;
    }

    public void setThursday(final ScheduleTimes thursday) {
        this.thursday = thursday;
    }

    public ScheduleTimes getFriday() {
        return friday;
    }

    public void setFriday(final ScheduleTimes friday) {
        this.friday = friday;
    }

    public ScheduleTimes getSaturday() {
        return saturday;
    }

    public void setSaturday(final ScheduleTimes saturday) {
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

        final WeeklySchedule that = (WeeklySchedule) o;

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
