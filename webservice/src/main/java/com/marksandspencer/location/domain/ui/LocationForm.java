package com.marksandspencer.location.domain.ui;

/**
 * This is used for the basic ui that can be found at the root of the project.
 */
public class LocationForm {

    private String locationId;

    private String name;

    private String description;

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
}
