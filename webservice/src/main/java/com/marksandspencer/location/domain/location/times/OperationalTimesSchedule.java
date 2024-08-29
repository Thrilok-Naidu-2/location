package com.marksandspencer.location.domain.location.times;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "base",
        "exceptions"
        })
public class OperationalTimesSchedule {

    @JsonProperty
    @Schema(description = "Base times for the trading hour object")
    private WeeklySchedule base;

    @JsonProperty
    @Schema(description = "Exception times - based on I0005/Site/TradingHoursException")
    private List<WeeklyScheduleExceptionLocationTime> exceptions;

    public WeeklySchedule getBase() {
        return base;
    }

    public OperationalTimesSchedule() {
    }

    public OperationalTimesSchedule(final WeeklySchedule base, final List<WeeklyScheduleExceptionLocationTime> exceptions) {
        this.base = base;
        this.exceptions = exceptions;
    }

    public void setBase(final WeeklySchedule base) {
        this.base = base;
    }

    public List<WeeklyScheduleExceptionLocationTime> getExceptions() {
        return exceptions;
    }

    public void setExceptions(final List<WeeklyScheduleExceptionLocationTime> exceptions) {
        this.exceptions = exceptions;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final OperationalTimesSchedule that = (OperationalTimesSchedule) o;

        return new EqualsBuilder()
                .append(base, that.base)
                .append(exceptions, that.exceptions)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(base)
                .append(exceptions)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("base", base)
                .append("exceptions", exceptions)
                .toString();
    }
}
