package com.marksandspencer.dataextract.domain.response;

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
@XmlType(propOrder = {
		"locationId",
		"site",
		"storeTypeCode"
		})
@JsonRootName(value = "listing")
public class LocationListing {

	@JsonProperty
	private String locationId;

	@JsonProperty
	private String site;

	@JsonProperty
	private String storeTypeCode;

	public LocationListing() {
	}

	public LocationListing(final String locationId, final String site, final String storeTypeCode) {
		this.locationId = locationId;
		this.site = site;
		this.storeTypeCode = storeTypeCode;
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
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final LocationListing that = (LocationListing) o;
        if (locationId != null ? !locationId.equals(that.locationId) : that.locationId != null) {
            return false;
        }
        if (site != null ? !site.equals(that.site) : that.site != null) {
            return false;
        }
        return storeTypeCode != null ? storeTypeCode.equals(that.storeTypeCode) : that.storeTypeCode == null;
    }

    @Override
    public int hashCode() {
        int result = locationId != null ? locationId.hashCode() : 0;
        result = 31 * result + (site != null ? site.hashCode() : 0);
        result = 31 * result + (storeTypeCode != null ? storeTypeCode.hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "LocationListing{"
                + "locationId='" + locationId + '\''
                + ", site='" + site + '\''
                + ", storeTypeCode='" + storeTypeCode + '\''
                + '}';
    }
}
