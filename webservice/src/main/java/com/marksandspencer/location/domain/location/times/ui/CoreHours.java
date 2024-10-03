package com.marksandspencer.location.domain.location.times.ui;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


@JsonPropertyOrder({
        "day",
        "open",
        "close"
        })
public class CoreHours {

    @JsonProperty
    private String day;

    @JsonProperty
    private String open;

    @JsonProperty
    private String close;

    public CoreHours() {
    }

    public CoreHours(final String day, final String open, final String close) {
        this.day = day;
        this.open = open;
        this.close = close;
    }


    public String getDay() {
        return day;
    }

    public void setDay(String day) {
        this.day = day;
    }

    public String getOpen() {
        return open;
    }

    public void setOpen(String open) {
        this.open = open;
    }

    public String getClose() {
        return close;
    }

    public void setClose(String close) {
        this.close = close;
    }


    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final CoreHours that = (CoreHours) o;

        return new EqualsBuilder()
                .append(day, that.day)
                .append(open, that.open)
                .append(close, that.close)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(day)
                .append(open)
                .append(close)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("day", day)
                .append("open", open)
                .append("close", close)
                .toString();
    }


}
