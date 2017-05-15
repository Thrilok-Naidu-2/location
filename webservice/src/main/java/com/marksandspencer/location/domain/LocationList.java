package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;
import org.springframework.data.domain.PageImpl;

import javax.xml.bind.annotation.XmlRootElement;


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
	private PageImpl<LocationListing> listing;

	public LocationList() {
	}

	public LocationList(final PageImpl<LocationListing> listing) {
		this.listing = listing;
	}

	public PageImpl<LocationListing> getListing() {
		return listing;
	}

	public void setListing(final PageImpl<LocationListing> listing) {
		this.listing = listing;
	}

	@Override
	public String toString() {
		return "LocationList{"
				+ "listing="
				+ listing
				+ '}';
	}
}
