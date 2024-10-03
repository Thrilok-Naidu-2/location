package com.marksandspencer.stack.domain.times;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

public class LocationTimesTest {

    @JsonProperty
    private String locationId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private OperationalTimesScheduleTest tradingHours;

    public LocationTimesTest() {
    }

    public LocationTimesTest(final String locationId, final OperationalTimesScheduleTest tradingHours) {
        this.locationId = locationId;
        setTradingHours(tradingHours);
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(final String locationId) {
        this.locationId = locationId;
    }

    public OperationalTimesScheduleTest getTradingHours() {
        return tradingHours;
    }

    public void setTradingHours(final OperationalTimesScheduleTest tradingHours) {
        this.tradingHours = isAnyTimeSet(tradingHours) ? tradingHours : null;
    }

    private static boolean isAnyTimeSet(final OperationalTimesScheduleTest tradingHours) {
        return tradingHours != null && (tradingHours.getBase() != null || tradingHours.getExceptions() != null);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final LocationTimesTest that = (LocationTimesTest) o;

        return new EqualsBuilder()
                .append(locationId, that.locationId)
                .append(tradingHours, that.tradingHours)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locationId)
                .append(tradingHours)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("locationId", locationId)
                .append("tradingHours", tradingHours)
                .toString();
    }
}
