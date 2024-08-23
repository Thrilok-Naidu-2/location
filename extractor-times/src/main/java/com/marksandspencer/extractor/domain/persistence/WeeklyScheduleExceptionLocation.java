package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDate;

public class WeeklyScheduleExceptionLocation {

    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate validFrom;

    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private LocalDate validTo;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private WeeklySchedule exception;

    public WeeklyScheduleExceptionLocation() {
    }

    public WeeklyScheduleExceptionLocation(final LocalDate validFrom, final LocalDate validTo, final WeeklySchedule exception) {
        this.validFrom = validFrom;
        this.validTo = validTo;
        this.exception = exception;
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

    public WeeklySchedule getException() {
        return exception;
    }

    public void setException(final WeeklySchedule exception) {
        this.exception = exception;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final WeeklyScheduleExceptionLocation that = (WeeklyScheduleExceptionLocation) o;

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
