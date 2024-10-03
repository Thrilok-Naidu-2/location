package com.marksandspencer.dataextract.testdata;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class TestData {

    //TODO - change to use location domain

    private String locationId;

    private String locationName;

    private String sapSiteCode;

    public TestData() {
    }

    public TestData(String locationId, String sapSiteCode, String locationName) {
        this.setLocationId(locationId);
        this.setLocationName(locationName);
        this.setSapSiteCode(sapSiteCode);
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }




    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        TestData testData = (TestData) o;

        return new EqualsBuilder()
                .append(locationId, testData.locationId)
                .append(sapSiteCode, testData.sapSiteCode)
                .append(locationName, testData.locationName)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locationId)
                .append(sapSiteCode)
                .append(locationName)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "TestData{"
                + "location='" + locationId
                + "sapSiteCode=" + sapSiteCode
                + "locationName=" + locationName
                + '}';
    }


}
