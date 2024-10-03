package com.marksandspencer.stack.domain.times;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class OperationalTimesScheduleTest {

    //lastUpdated is not needed to be sent to the client atm
    @JsonIgnore
    private Instant lastUpdated;

    private WeeklyScheduleTest base;

    private List<WeeklyScheduleExceptionTest> exceptions;

    public WeeklyScheduleTest getBase() {
        return base;
    }

    public OperationalTimesScheduleTest() {
    }

    public OperationalTimesScheduleTest(final Instant lastUpdated, final WeeklyScheduleTest base, final List<WeeklyScheduleExceptionTest> exceptions) {
        this.lastUpdated = lastUpdated;
        this.base = base;
        this.exceptions = exceptions;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public void setBase(final WeeklyScheduleTest base) {
        this.base = base;
    }

    public List<WeeklyScheduleExceptionTest> getExceptions() {
        return exceptions;
    }

    public void setExceptions(final List<WeeklyScheduleExceptionTest> exceptions) {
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

        final OperationalTimesScheduleTest that = (OperationalTimesScheduleTest) o;

        return new EqualsBuilder()
                .append(lastUpdated, that.lastUpdated)
                .append(base, that.base)
                .append(exceptions, that.exceptions)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(lastUpdated)
                .append(base)
                .append(exceptions)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("lastUpdated", lastUpdated)
                .append("base", base)
                .append("exceptions", exceptions)
                .toString();
    }
}
