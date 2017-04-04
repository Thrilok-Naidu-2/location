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
		"site",
		"storeTypeCode"
		})
@XmlType
@JsonRootName(value = "listing")
//@XmlRootElement(name = "listing")
public class LocationListing {

	@JsonProperty
	private String locationId;

	@JsonProperty
	private String site;

	/**
	 * This is the type of location, e.g. store or depot.
	 */
	@JsonProperty
	private String storeTypeCode;

	public LocationListing() {
	}

	public LocationListing(final String locationId, final String name, final String type) {
		this.locationId = locationId;
		this.site = name;
		this.storeTypeCode = type;
	}

	public String getLocationId() {
		return locationId;
	}

	public void setLocationId(final String locationId) {
		this.locationId = locationId;
	}

	public String getSite() {
		return site;
	}

	public void setSite(final String site) {
		this.site = site;
	}

	public String getStoreTypeCode() {
		return storeTypeCode;
	}

	public void setStoreTypeCode(final String storeTypeCode) {
		this.storeTypeCode = storeTypeCode;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) return true;
		if (o == null || getClass() != o.getClass()) return false;

		final LocationListing that = (LocationListing) o;

		if (!locationId.equals(that.locationId)) return false;
		if (!site.equals(that.site)) return false;
		return storeTypeCode.equals(that.storeTypeCode);
	}

	@Override
	public int hashCode() {
		int result = locationId.hashCode();
		result = 31 * result + site.hashCode();
		result = 31 * result + storeTypeCode.hashCode();
		return result;
	}

	@Override
	public String toString() {
		return "LocationListing{"
				+ "locationId='" + locationId + '\''
				+ ", name='" + site + '\''
				+ ", type='" + storeTypeCode + '\''
				+ '}';
	}
}
