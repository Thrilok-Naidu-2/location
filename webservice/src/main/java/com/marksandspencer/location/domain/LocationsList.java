package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;

import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder( {
        "listing"
        })
@JsonRootName(value = "locations")
// the below two lines put a wrapper around the json
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
@JsonTypeName("locations")
@XmlRootElement(name = "locations")
public class LocationsList {

    @JsonProperty("listing")
    private List<Location> listing;

    public LocationsList() {
    }

    public LocationsList(final List<Location> listing) {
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
        return "LocationsList{"
                + "listing="
                + listing
                + '}';
    }
}

