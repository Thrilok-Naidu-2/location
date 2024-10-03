package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class OperationalTimesSchedule {

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    private String messageId;

    private WeeklySchedule base;

    private List<WeeklyScheduleExceptionLocation> exceptions;

    public WeeklySchedule getBase() {
        return base;
    }

    public OperationalTimesSchedule() {
    }

    public OperationalTimesSchedule(final Instant lastUpdatedSource, String messageId, final WeeklySchedule base, final List<WeeklyScheduleExceptionLocation> exceptions) {
        this.lastUpdatedSource = lastUpdatedSource;
        this.messageId = messageId;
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

    public List<WeeklyScheduleExceptionLocation> getExceptions() {
        return exceptions;
    }

    public void setExceptions(final List<WeeklyScheduleExceptionLocation> exceptions) {
        this.exceptions = exceptions;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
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
                .append(lastUpdatedSource, that.lastUpdatedSource)
                .append(messageId, that.messageId)
                .append(base, that.base)
                .append(exceptions, that.exceptions)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(lastUpdatedSource)
                .append(messageId)
                .append(base)
                .append(exceptions)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("messageId", messageId)
                .append("base", base)
                .append("exceptions", exceptions)
                .toString();
    }
}
