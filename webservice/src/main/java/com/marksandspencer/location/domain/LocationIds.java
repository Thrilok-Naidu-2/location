package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "locationId"
        })
@XmlType(propOrder = {
        "locationId"
        })
@XmlRootElement(name = "locations")
public class LocationIds {

    @JsonProperty("locationId")
    private List<String> locationId;

    public List<String> getLocationId() {
        return locationId;
    }

    public void setLocationId(final List<String> locationId) {
        this.locationId = locationId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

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