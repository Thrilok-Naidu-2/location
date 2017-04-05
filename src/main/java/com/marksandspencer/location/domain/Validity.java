package com.marksandspencer.location.domain;

/**
 * Created by c2072347 on 29/03/2017.
 */

import com.thoughtworks.xstream.annotations.XStreamAlias;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Validity", propOrder =
        {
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

    public void setSunday(final DayOfWeek sunday) {
        this.sunday = sunday;
    }

    public DayOfWeek getMonday() {
        return monday;
    }

    public void setMonday(final DayOfWeek monday) {
        this.monday = monday;
    }

    public DayOfWeek getTuesday() {
        return tuesday;
    }

    public void setTuesday(final DayOfWeek tuesday) {
        this.tuesday = tuesday;
    }

    public DayOfWeek getWednesday() {
        return wednesday;
    }

    public void setWednesday(final DayOfWeek wednesday) {
        this.wednesday = wednesday;
    }

    public DayOfWeek getThursday() {
        return thursday;
    }

    public void setThursday(final DayOfWeek thursday) {
        this.thursday = thursday;
    }

    public DayOfWeek getFriday() {
        return friday;
    }

    public void setFriday(final DayOfWeek friday) {
        this.friday = friday;
    }

    public DayOfWeek getSaturday() {
        return saturday;
    }

    public void setSaturday(final DayOfWeek saturday) {
        this.saturday = saturday;
    }




}
