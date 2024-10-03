package com.marksandspencer.stack.domain.times;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalTimeIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalTimeIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalTime;

public class ScheduleTimesTest {


    @JsonProperty
    @JsonDeserialize(using = CustomLocalTimeIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalTimeIsoSerializer.class)
    private LocalTime start;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalTimeIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalTimeIsoSerializer.class)
    private LocalTime end;


    public ScheduleTimesTest(final LocalTime start, final LocalTime end) {
        this.start = start;
        this.end = end;
    }

    public ScheduleTimesTest() {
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

        final ScheduleTimesTest that = (ScheduleTimesTest) o;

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
