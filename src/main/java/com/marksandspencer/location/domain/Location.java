package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

/**
 * This class holds the full details of the location objects.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"locationId",
		"name",
		"type",
		"postcode"
		})
@XmlType(propOrder = {
		"locationId",
		"name",
		"type",
		"postcode"
		})
@XmlRootElement(name = "location")
@XStreamAlias("location")
// This is the annotation for MongoDB
@Document(collection = "LocationTest")
public class Location {

	@JsonProperty
	@Id
	private String locationId;

	@JsonProperty
	private String name;

	/**
	 * This is the type of location, e.g. store or depot.
	 */
	@JsonProperty
	private String type;

	@JsonProperty
	private String postcode;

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

	public String getPostcode() {
		return postcode;
	}

	public void setPostcode(final String postcode) {
		this.postcode = postcode;
	}

	@Override
	public String toString() {
		return "Location{"
				+ "locationId='" + locationId + '\''
				+ ", name='" + name + '\''
				+ ", type='" + type + '\''
				+ ", postcode='" + postcode + '\''
				+ '}';
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;

		final Location location = (Location) o;

		if (!locationId.equals(location.locationId)) return false;
		if (!name.equals(location.name)) return false;
		if (!type.equals(location.type)) return false;
		return postcode.equals(location.postcode);
	}

	@Override
	public int hashCode() {
		int result = locationId.hashCode();
		result = 31 * result + name.hashCode();
		result = 31 * result + type.hashCode();
		result = 31 * result + postcode.hashCode();
		return result;
	}
}
