package com.marksandspencer.dataextract.domain.location.times;

import com.fasterxml.jackson.annotation.JsonInclude;

public class WeeklyScheduleForExceptionLocationTimes extends WeeklySchedule {

    public WeeklyScheduleForExceptionLocationTimes() {
        super();
    }

    public WeeklyScheduleForExceptionLocationTimes(final ScheduleTimes sunday, final ScheduleTimes monday, final ScheduleTimes tuesday, final ScheduleTimes wednesday, final ScheduleTimes thursday, final ScheduleTimes friday, final ScheduleTimes saturday) {
        super(nullIfNoTimeSet(sunday), nullIfNoTimeSet(monday), nullIfNoTimeSet(tuesday), nullIfNoTimeSet(wednesday), nullIfNoTimeSet(thursday), nullIfNoTimeSet(friday), nullIfNoTimeSet(saturday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimes getSunday() {
        return super.getSunday();
    }

    @Override
    public void setSunday(final ScheduleTimes sunday) {
        super.setSunday(nullIfNoTimeSet(sunday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimes getMonday() {
        return super.getMonday();
    }

    @Override
    public void setMonday(final ScheduleTimes monday) {
        super.setMonday(nullIfNoTimeSet(monday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimes getTuesday() {
        return super.getTuesday();
    }

    @Override
    public void setTuesday(final ScheduleTimes tuesday) {
        super.setTuesday(nullIfNoTimeSet(tuesday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimes getWednesday() {
        return super.getWednesday();
    }

    @Override
    public void setWednesday(final ScheduleTimes wednesday) {
        super.setWednesday(nullIfNoTimeSet(wednesday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimes getThursday() {
        return super.getThursday();
    }

    @Override
    public void setThursday(final ScheduleTimes thursday) {
        super.setThursday(nullIfNoTimeSet(thursday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimes getFriday() {
        return super.getFriday();
    }

    @Override
    public void setFriday(final ScheduleTimes friday) {
        super.setFriday(nullIfNoTimeSet(friday));
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    @Override
    public ScheduleTimes getSaturday() {
        return super.getSaturday();
    }

    @Override
    public void setSaturday(final ScheduleTimes saturday) {
        super.setSaturday(nullIfNoTimeSet(saturday));
    }

    private static ScheduleTimes nullIfNoTimeSet(ScheduleTimes scheduleTimes) {
        return isAnyTimeSet(scheduleTimes) ? scheduleTimes : null;
    }

    private static boolean isAnyTimeSet(ScheduleTimes scheduleTimes) {
        return scheduleTimes != null && (scheduleTimes.getStart() != null || scheduleTimes.getEnd() != null);
    }

}
