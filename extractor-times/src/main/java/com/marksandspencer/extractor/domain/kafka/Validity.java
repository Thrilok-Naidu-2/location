package com.marksandspencer.extractor.domain.kafka;

import com.thoughtworks.xstream.annotations.XStreamAlias;

public class Validity {

    @XStreamAlias("Sunday")
    private TimeRange sunday;

    @XStreamAlias("Monday")
    private TimeRange monday;

    @XStreamAlias("Tuesday")
    private TimeRange tuesday;

    @XStreamAlias("Wednesday")
    private TimeRange wednesday;

    @XStreamAlias("Thursday")
    private TimeRange thursday;

    @XStreamAlias("Friday")
    private TimeRange friday;

    @XStreamAlias("Saturday")
    private TimeRange saturday;

    public Validity() {
    }

    public Validity(final TimeRange sunday, final TimeRange monday, final TimeRange tuesday, final TimeRange wednesday, final TimeRange thursday, final TimeRange friday, final TimeRange saturday) {
        this.sunday = sunday;
        this.monday = monday;
        this.tuesday = tuesday;
        this.wednesday = wednesday;
        this.thursday = thursday;
        this.friday = friday;
        this.saturday = saturday;
    }

    public TimeRange getSunday() {
        return sunday;
    }

    public void setSunday(final TimeRange sunday) {
        this.sunday = sunday;
    }

    public TimeRange getMonday() {
        return monday;
    }

    public void setMonday(final TimeRange monday) {
        this.monday = monday;
    }

    public TimeRange getTuesday() {
        return tuesday;
    }

    public void setTuesday(final TimeRange tuesday) {
        this.tuesday = tuesday;
    }

    public TimeRange getWednesday() {
        return wednesday;
    }

    public void setWednesday(final TimeRange wednesday) {
        this.wednesday = wednesday;
    }

    public TimeRange getThursday() {
        return thursday;
    }

    public void setThursday(final TimeRange thursday) {
        this.thursday = thursday;
    }

    public TimeRange getFriday() {
        return friday;
    }

    public void setFriday(final TimeRange friday) {
        this.friday = friday;
    }

    public TimeRange getSaturday() {
        return saturday;
    }

    public void setSaturday(final TimeRange saturday) {
        this.saturday = saturday;
    }

}
