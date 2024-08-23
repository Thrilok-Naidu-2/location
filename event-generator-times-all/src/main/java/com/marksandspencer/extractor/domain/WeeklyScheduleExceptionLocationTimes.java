package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.helper.CustomEpochMilliLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDate;

public class WeeklyScheduleExceptionLocationTimes {

    @JsonDeserialize(using = CustomEpochMilliLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate validFrom;

    @JsonDeserialize(using = CustomEpochMilliLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate validTo;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private WeeklyScheduleForExceptionLocationTimes exception;

    public WeeklyScheduleExceptionLocationTimes() {
    }

    public WeeklyScheduleExceptionLocationTimes(final LocalDate validFrom, final LocalDate validTo, final WeeklyScheduleForExceptionLocationTimes exception) {
        this.validFrom = validFrom;
        this.validTo = validTo;
        setException(exception);
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(final LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setValidTo(final LocalDate validTo) {
        this.validTo = validTo;
    }

    public WeeklyScheduleForExceptionLocationTimes getException() {
        return exception;
    }

    public void setException(final WeeklyScheduleForExceptionLocationTimes exception) {
        this.exception = isAnyDaySet(exception) ? exception : null;
    }

    private static boolean isAnyDaySet(final WeeklyScheduleForExceptionLocationTimes exception) {
        return exception != null && (exception.getSunday() != null || exception.getMonday() != null || exception.getTuesday() != null || exception.getWednesday() != null || exception.getThursday() != null || exception.getFriday() != null || exception.getSaturday() != null);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final WeeklyScheduleExceptionLocationTimes that = (WeeklyScheduleExceptionLocationTimes) o;

        return new EqualsBuilder()
                .append(validFrom, that.validFrom)
                .append(validTo, that.validTo)
                .append(exception, that.exception)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(validFrom)
                .append(validTo)
                .append(exception)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("validFrom", validFrom)
                .append("validTo", validTo)
                .append("exception", exception)
                .toString();
    }
}
