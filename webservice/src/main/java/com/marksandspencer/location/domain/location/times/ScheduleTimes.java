package com.marksandspencer.location.domain.location.times;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalTimeIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalTimeIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalTime;

public class ScheduleTimes {

    @JsonProperty
    @JsonSerialize(using = CustomLocalTimeIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalTimeIsoDeserializer.class)

    @Schema(description = "The time the store open/start of trading. ")
    private LocalTime start;

    @JsonProperty
    @JsonSerialize(using = CustomLocalTimeIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalTimeIsoDeserializer.class)

    @Schema(description = "The time the store closes/end of trading")
    private LocalTime end;

    public ScheduleTimes() {
    }

    public ScheduleTimes(final LocalTime start, final LocalTime end) {
        this.start = start;
        this.end = end;
    }

    public LocalTime getStart() {
        return start;
    }

    public void setStart(final LocalTime start) {
        this.start = start;
    }

    public LocalTime getEnd() {
        return end;
    }

    public void setEnd(final LocalTime end) {
        this.end = end;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ScheduleTimes that = (ScheduleTimes) o;

        return new EqualsBuilder()
                .append(start, that.start)
                .append(end, that.end)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(start)
                .append(end)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("start", start)
                .append("end", end)
                .toString();
    }
}
