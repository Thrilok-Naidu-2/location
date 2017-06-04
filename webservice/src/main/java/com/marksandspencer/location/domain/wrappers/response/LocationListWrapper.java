package com.marksandspencer.location.domain.wrappers.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.marksandspencer.location.domain.Location;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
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
@XmlType(propOrder = {
		"locations"
		})
// the below two lines put a wrapper around the json
//@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.WRAPPER_OBJECT)
//@JsonTypeName("locations")
@XmlRootElement(name = "locations")
public class LocationListWrapper {

    @JsonProperty("locations")
    private List<Location> locations;

    public LocationListWrapper() {
    }

    public LocationListWrapper(final List<Location> locations) {
        this.locations = locations;
    }

	@XmlElement(name = "location")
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

