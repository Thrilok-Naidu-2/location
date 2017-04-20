package com.marksandspencer.dataextract.domain.response;

import com.fasterxml.jackson.annotation.*;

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
public class LocationList {

	@JsonProperty("listing")
	private List<LocationListing> listing;

	public LocationList() {
	}

	public LocationList(final List<LocationListing> listing) {
		this.listing = listing;
	}

	public List<LocationListing> getListing() {
		return listing;
	}

	public void setListing(final List<LocationListing> listing) {
		this.listing = listing;
	}

	@Override
	public String toString() {
		return "LocationList{"
				+ "listing=" + listing
				+ '}';
	}
}
