package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;

import javax.xml.bind.annotation.XmlType;

/**
 * This LocationListing object contains a few key attributes from the main Location object.
 * It is used for quick reference or summaries by the users.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
		"locationId",
		"name",
		"description"
		})
@XmlType(propOrder = {
		"locationId",
		"name",
		"description"
		})
@JsonRootName(value = "listing")
public class LocationListing {

	@JsonProperty
	private String locationId;

	@JsonProperty
	private String name;

	@JsonProperty
	private String description;

	public LocationListing() {
	}

    public LocationListing(final String locationId, final String name, final String description) {
        this.locationId = locationId;
        this.name = name;
        this.description = description;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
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
        if (getName() != null ? !getName().equals(that.getName()) : that.getName() != null) {
            return false;
        }
        return getDescription() != null ? getDescription().equals(that.getDescription()) : that.getDescription() == null;
    }

    @Override
    public int hashCode() {
        int result = getLocationId() != null ? getLocationId().hashCode() : 0;
        result = 31 * result + (getName() != null ? getName().hashCode() : 0);
        result = 31 * result + (getDescription() != null ? getDescription().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "LocationListing{"
                + "locationId='" + locationId + '\''
                + ", name='" + name + '\''
                + ", description='" + description + '\''
                + '}';
    }
}
