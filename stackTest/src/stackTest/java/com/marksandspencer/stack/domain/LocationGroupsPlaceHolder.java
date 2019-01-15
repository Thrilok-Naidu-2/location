package com.marksandspencer.stack.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "#{@applicationConfig.getLocationsGroupsCollectionName()}")
public class LocationGroupsPlaceHolder {

    @Id
    private String locationId;

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }
}
