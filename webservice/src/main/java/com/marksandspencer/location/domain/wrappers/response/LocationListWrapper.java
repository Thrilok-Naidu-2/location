package com.marksandspencer.location.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import com.marksandspencer.location.domain.Location;

import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;

/**
 * This class is used to create a list of Location objects.
 * Wrappers are used to be able to return XML responses as well as JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "listing"
        })
@JsonRootName(value = "locations")
// the below two lines put a wrapper around the json
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("locations")
@XmlRootElement(name = "locations")
public class LocationListWrapper {

    @JsonProperty("listing")
    private List<Location> listing;

    public LocationListWrapper() {
    }

    public LocationListWrapper(final List<Location> listing) {
        this.listing = listing;
    }

    public List<Location> getListing() {
        return listing;
    }

    public void setListing(final List<Location> listing) {
        this.listing = listing;
    }

    @Override
    public String toString() {
        return "LocationListWrapper{"
                + "listing="
                + listing
                + '}';
    }
}

