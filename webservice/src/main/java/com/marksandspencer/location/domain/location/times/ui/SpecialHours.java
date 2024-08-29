package com.marksandspencer.location.domain.location.times.ui;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


@JsonPropertyOrder({
        "name",
        "description",
        "state",
        "date",
        "openTime",
        "closeTime"
        })
public class SpecialHours {

    @JsonProperty
    private String name;

    @JsonProperty
    private String description;

    @JsonProperty
    private String state;

    @JsonProperty
    private String date;

    @JsonProperty
    private String openTime;

    @JsonProperty
    private String closeTime;

    public SpecialHours() {
    }

    public SpecialHours(final String name, final String description, final String state, final String date, final String openTime, final String closeTime) {
        this.name = name;
        this.description = description;
        this.state = state;
        this.date = date;
        this.openTime = openTime;
        this.closeTime = closeTime;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getOpenTime() {
        return openTime;
    }

    public void setOpenTime(String openTime) {
        this.openTime = openTime;
    }

    public String getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(String closeTime) {
        this.closeTime = closeTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final SpecialHours that = (SpecialHours) o;

        return new EqualsBuilder()
                .append(name, that.name)
                .append(description, that.description)
                .append(state, that.state)
                .append(date, that.date)
                .append(openTime, that.openTime)
                .append(closeTime, that.closeTime)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(name)
                .append(description)
                .append(state)
                .append(date)
                .append(openTime)
                .append(closeTime)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("name", name)
                .append("description", description)
                .append("state", state)
                .append("date", date)
                .append("openTime", openTime)
                .append("closeTime", closeTime)
                .toString();
    }
}
