package com.marksandspencer.location.domain;

/**
 * Created by c2072347 on 29/03/2017.
 */

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.*;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Validity", propOrder = {
        "sunday",
        "monday",
        "tuesday",
        "wednesday",
        "thursday",
        "friday",
        "saturday"
})
public  class Validity {

    @XStreamAlias("Sunday")
    private DayOfWeek sunday;
    @XStreamAlias("Monday")
    private DayOfWeek monday;
    @XStreamAlias("Tuesday")
    private DayOfWeek tuesday;
    @XStreamAlias("Wednesday")
    private DayOfWeek wednesday;
    @XStreamAlias("Thursday")
    private DayOfWeek thursday;
    @XStreamAlias("Friday")
    private DayOfWeek friday;
    @XStreamAlias("Saturday")
    private DayOfWeek saturday;

    public DayOfWeek getSunday() {
        return sunday;
    }

    public void setSunday(DayOfWeek sunday) {
        this.sunday = sunday;
    }

    public DayOfWeek getMonday() {
        return monday;
    }

    public void setMonday(DayOfWeek monday) {
        this.monday = monday;
    }

    public DayOfWeek getTuesday() {
        return tuesday;
    }

    public void setTuesday(DayOfWeek tuesday) {
        this.tuesday = tuesday;
    }

    public DayOfWeek getWednesday() {
        return wednesday;
    }

    public void setWednesday(DayOfWeek wednesday) {
        this.wednesday = wednesday;
    }

    public DayOfWeek getThursday() {
        return thursday;
    }

    public void setThursday(DayOfWeek thursday) {
        this.thursday = thursday;
    }

    public DayOfWeek getFriday() {
        return friday;
    }

    public void setFriday(DayOfWeek friday) {
        this.friday = friday;
    }

    public DayOfWeek getSaturday() {
        return saturday;
    }

    public void setSaturday(DayOfWeek saturday) {
        this.saturday = saturday;
    }




}
