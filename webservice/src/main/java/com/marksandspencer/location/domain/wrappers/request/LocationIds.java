package com.marksandspencer.location.domain.wrappers.request;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.util.List;

/**
 * This class holds a list of location Ids that can be used to search the database for the respective locations.
 * We need it as a class so we can have a wrapper that also allows XML to post the list.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "locationId"
        })
public class LocationIds {

    @JsonProperty("locationId")
    @Schema(description = "A physical location that has the ability to hold stock. 13 digits to cover to Global Location Numbers. Mapping concatenation of I005/Site/IntlLocNo1, IntlLocNo2, IntLocNoInd")
    private List<String> locationId;

    public List<String> getLocationId() {
        return locationId;
    }

    public void setLocationId(final List<String> locationId) {
        this.locationId = locationId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final LocationIds that = (LocationIds) o;

        return new EqualsBuilder()
                .append(locationId, that.locationId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locationId)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "LocationIds{"
                + "locationId="
                + locationId
                + '}';
    }
}