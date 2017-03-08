package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;

import javax.xml.bind.annotation.XmlType;

/**
 * This class creates the location summary objects to go into the locations list.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"locationId",
		"name",
		"type"
		})
@XmlType(propOrder = {
		"locationId",
		"name",
		"type"
		})
@JsonRootName(value = "listing")
//@XmlRootElement(name = "listing")
public class LocationListing {

	@JsonProperty
	private String locationId;

	@JsonProperty
	private String name;

	/**
	 * This is the type of location, e.g. store or depot.
	 */
	@JsonProperty
	private String type;

	public LocationListing() {
	}

	public LocationListing(final String locationId, final String name, final String type) {
		this.locationId = locationId;
		this.name = name;
		this.type = type;
	}

	public String getLocationId() {
		return locationId;
	}

	public void setLocationId(final String locationId) {
		this.locationId = locationId;
	}

	public String getName() {
		return name;
	}

	public void setName(final String name) {
		this.name = name;
	}

	public String getType() {
		return type;
	}

	public void setType(final String type) {
		this.type = type;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;

		final LocationListing that = (LocationListing) o;

		if (!locationId.equals(that.locationId)) return false;
		if (!name.equals(that.name)) return false;
		return type.equals(that.type);
	}

	@Override
	public int hashCode() {
		int result = locationId.hashCode();
		result = 31 * result + name.hashCode();
		result = 31 * result + type.hashCode();
		return result;
	}

	@Override
	public String toString() {
		return "LocationListing{"
				+ "locationId='" + locationId + '\''
				+ ", name='" + name + '\''
				+ ", type='" + type + '\''
				+ '}';
	}
}
