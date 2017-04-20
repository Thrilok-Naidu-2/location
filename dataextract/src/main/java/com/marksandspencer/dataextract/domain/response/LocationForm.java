package com.marksandspencer.dataextract.domain.response;

public class LocationForm {

    private String locationId;

    private String site;

    private String storeTypeCode;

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
}
