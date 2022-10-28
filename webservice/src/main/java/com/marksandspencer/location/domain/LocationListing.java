package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;

/**
 * This LocationListing object contains a few key attributes from the main Location object.
 * It is used for quick reference or summaries by the users.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"locationId",
		"locationName",
		"locationDescription",
		"legacyShortDesc",
		"sapSiteCode",
        "salesOrganisation",
        "locationType"
		})
@JsonRootName(value = "listing")
public class LocationListing {

	@JsonProperty
	private String locationId;

	@JsonProperty
	private String locationName;

	@JsonProperty
	private String locationDescription;

    @JsonProperty
    private String legacyShortDesc;

    @JsonProperty
    private String sapSiteCode;

    @JsonProperty
    private String salesOrganisation;

    @JsonProperty
    private LocationEnums.LocationType locationType;

	public LocationListing() {
	}

    public LocationListing(final String locationId, final String locationName, final String description) {
        this.locationId = locationId;
        this.locationName = locationName;
        this.locationDescription = description;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(final String locationId) {
        this.locationId = locationId;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(final String locationName) {
        this.locationName = locationName;
    }

    public String getLocationDescription() {
        return locationDescription;
    }

    public void setLocationDescription(final String description) {
        this.locationDescription = description;
    }

    public String getLegacyShortDesc() {
        return legacyShortDesc;
    }

    public void setLegacyShortDesc(String legacyShortDesc) {
        this.legacyShortDesc = legacyShortDesc;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public String getSalesOrganisation() {
        return salesOrganisation;
    }

    public void setSalesOrganisation(String salesOrganisation) {
        this.salesOrganisation = salesOrganisation;
    }

    public LocationEnums.LocationType getLocationType() {
        return locationType;
    }

    public void setLocationType(LocationEnums.LocationType locationType) {
        this.locationType = locationType;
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

        if (getLocationId() != null ? !getLocationId().equals(that.getLocationId()) : that.getLocationId() != null) {
            return false;
        }
        if (getLocationName() != null ? !getLocationName().equals(that.getLocationName()) : that.getLocationName() != null) {
            return false;
        }
        if (getLocationDescription() != null ? !getLocationDescription().equals(that.getLocationDescription()) : that.getLocationDescription() != null) {
            return false;
        }
        if (getLegacyShortDesc() != null ? !getLegacyShortDesc().equals(that.getLegacyShortDesc()) : that.getLegacyShortDesc() != null) {
            return false;
        }
        if (getSalesOrganisation() != null ? !getSalesOrganisation().equals(that.getSalesOrganisation()) : that.getSalesOrganisation() != null) {
            return false;
        }
        if (getSapSiteCode() != null ? !getSapSiteCode().equals(that.getSapSiteCode()) : that.getSapSiteCode() != null) {
            return false;
        }
        return getLocationType() != null ? getLocationType().equals(that.getLocationType()) : that.getLocationType() == null;
    }

    @Override
    public int hashCode() {
        int result = getLocationId() != null ? getLocationId().hashCode() : 0;
        result = 31 * result + (getLocationName() != null ? getLocationName().hashCode() : 0);
        result = 31 * result + (getLocationDescription() != null ? getLocationDescription().hashCode() : 0);
        result = 31 * result + (getLegacyShortDesc() != null ? getLegacyShortDesc().hashCode() : 0);
        result = 31 * result + (getSapSiteCode() != null ? getSapSiteCode().hashCode() : 0);
        result = 31 * result + (getSalesOrganisation() != null ? getSalesOrganisation().hashCode() : 0);
        result = 31 * result + (getLocationType() != null ? getLocationType().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "LocationListing{"
                + "locationId='" + locationId + '\''
                + ", locationName='" + locationName + '\''
                + ", locationDescription='" + locationDescription + '\''
                + ", legacyShortDesc='" + legacyShortDesc + '\''
                + ", sapSiteCode='" + sapSiteCode + '\''
                + ", salesOrganisation='" + salesOrganisation + '\''
                + ", locationType='" + locationType + '\''
                + '}';
    }
}
