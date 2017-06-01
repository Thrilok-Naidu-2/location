package com.marksandspencer.extractor.domain.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "Location")
public class Location {
    @Id
    private String locationId;

    private String sapSiteCode;

    private String locationName;

    private String locationType;

    private String locationDescription;

    private String locationOpeningDate;

    private String locationClosingDate;

    private String locationStatus;

    private String currencyCode;

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(final String locationId) {
        this.locationId = locationId;
    }

    public String getSapSiteCode() {
        return  sapSiteCode; }

    public void setSapSiteCode(final String sapSiteCode) {
        this.sapSiteCode = sapSiteCode; }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(final String locationName) {
        this.locationName = locationName;
    }

    public String getLocationType() {
        return locationType;
    }

    public void setLocationType(final String locationType) {
        this.locationType = locationType;
    }

    public String getLocationDescription() {
        return locationDescription;
    }

    public void setLocationDescription(final String locationDescription) {
        this.locationDescription = locationDescription;
    }

    public String getLocationOpeningDate() {
        return locationOpeningDate;
    }

    public void setLocationOpeningDate(final String locationOpeningDate) {
        this.locationOpeningDate = locationOpeningDate;
    }

    public String getLocationClosingDate() {
        return locationClosingDate;
    }

    public void setLocationClosingDate(final String locationClosingDate) {
        this.locationClosingDate = locationClosingDate;
    }

    public String getLocationStatus() {
        return locationStatus;
    }

    public void setLocationStatus(final String locationStatus) {
        this.locationStatus = locationStatus;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(final String currencyCode) {
        this.currencyCode = currencyCode;
    }
}

