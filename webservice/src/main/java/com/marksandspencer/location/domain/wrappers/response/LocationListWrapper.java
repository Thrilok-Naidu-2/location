package com.marksandspencer.location.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.response.MessageResponse;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/**
 * This class is used to create a list of Location objects.
 * Wrappers are used to be able to return XML responses as well as JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "locations"
        })
@JsonRootName(value = "locations")
public class LocationListWrapper extends MessageResponse {

    @JsonProperty("locations")
    @Schema(description = "List of locations attached to the store group. From SAP each location / group link is published individually. Use MSGFN to verify in delete, insert or change: 0003 is delete, 0004 and 0005 is change, 0009 is new record")
    private List<Location> locations;

    public LocationListWrapper() {
    }

    public LocationListWrapper(final List<Location> locations) {
        this.locations = locations;
    }

    public List<Location> getLocations() {
        return locations;
    }

    public void setLocations(final List<Location> locations) {
        this.locations = locations;
    }

    @Override
    public String toString() {
        return "LocationListWrapper{"
                + "locations="
                + locations.toString()
                + '}';
    }
}

