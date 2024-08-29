package com.marksandspencer.location.domain.location.times;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@JsonPropertyOrder({
        "locationId",
        "tradingHours"
        })
@Document(collection = "#{@applicationConfig.getLocationTimesCollection() }")
public class LocationTimes {

    @JsonProperty
    @Id
    @Schema(description = "A physical location that has the ability to hold stock. 13 digits to cover to Global Location Numbers. Mapping concatenation of I005/Site/IntlLocNo1, IntlLocNo2, IntLocNoInd)")
    private String locationId;

    @JsonProperty
    @Schema(description = "Based on I0005/Site/GoodsReceipt. Tech debt in version 2.0 and to be removed when subscribers agree")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private OperationalTimesSchedule tradingHours;

    public LocationTimes() {
    }

    public LocationTimes(final String locationId, final OperationalTimesSchedule tradingHours) {
        this.locationId = locationId;
        setTradingHours(tradingHours);
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(final String locationId) {
        this.locationId = locationId;
    }

    public OperationalTimesSchedule getTradingHours() {
        return tradingHours;
    }

    public void setTradingHours(final OperationalTimesSchedule tradingHours) {
        this.tradingHours = isAnyTimeSet(tradingHours) ? tradingHours : null;
    }

    private static boolean isAnyTimeSet(final OperationalTimesSchedule tradingHours) {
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

        final LocationTimes that = (LocationTimes) o;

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
