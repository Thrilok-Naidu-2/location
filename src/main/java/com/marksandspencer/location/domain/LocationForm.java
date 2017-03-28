package com.marksandspencer.location.domain;

public class LocationForm {

    private String locationId;

    private String name;

    private String type;

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(final String locationId) {
        this.locationId = locationId;
    }

    public String getType() {
        return type;
    }

    public void setType(final String type) {
        this.type = type;
    }


    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

}
