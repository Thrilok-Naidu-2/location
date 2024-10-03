package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class OperationalTimesSchedule {

    //lastUpdated is not needed to be sent to the client atm
    @JsonIgnore
    private Instant lastUpdated;

    private WeeklySchedule base;

    private String messageId;

    private List<WeeklyScheduleExceptionLocationTimes> exceptions;

    public WeeklySchedule getBase() {
        return base;
    }

    public OperationalTimesSchedule() {
    }

    public OperationalTimesSchedule(final Instant lastUpdated, final WeeklySchedule base, final List<WeeklyScheduleExceptionLocationTimes> exceptions) {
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

    public void setBase(final WeeklySchedule base) {
        this.base = base;
    }

    public List<WeeklyScheduleExceptionLocationTimes> getExceptions() {
        return exceptions;
    }

    public void setExceptions(final List<WeeklyScheduleExceptionLocationTimes> exceptions) {
        this.exceptions = exceptions;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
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
                .append(lastUpdated, that.lastUpdated)
                .append(base, that.base)
                .append(exceptions, that.exceptions)
                .append(messageId, that.messageId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(lastUpdated)
                .append(base)
                .append(exceptions)
                .append(messageId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("lastUpdated", lastUpdated)
                .append("base", base)
                .append("exceptions", exceptions)
                .append("messageId", messageId)
                .toString();
    }
}
