package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "locationId",
        "sapSiteCode",
        "locationName",
        "locationCategory",
        "locationClass",
        "locationStatus",
        "locationOpeningDate",
        "locationClosingDate",
        "timeZoneOffset",
        "currencyCode",
        "locationOpenForDeliveriesDate",
        "locationManagerId",
        "locationHierarchies",
        "latitude",
        "longtitude",
        "locationDescription"
        })
@XmlType(propOrder = {
        "locationId",
        "sapSiteCode",
        "locationName",
        "locationCategory",
        "locationClass",
        "locationStatus",
        "locationOpeningDate",
        "locationClosingDate",
        "timeZoneOffset",
        "currencyCode",
        "locationOpenForDeliveriesDate",
        "locationManagerId",
        "locationHierarchies",
        "latitude",
        "longitude",
        "locationDescription"
        })
@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "location")
@Document(collection = "Location")
public class Location {

    @JsonProperty
    @XStreamAlias("LocationId")
    @Id
    private String locationId;

    @JsonProperty
    @XStreamAlias("SapSiteCode")
    private String sapSiteCode;

    @JsonProperty
    @XStreamAlias("LocationOpeningDate")
    private String locationOpeningDate;

    @JsonProperty
    @XStreamAlias("LocationClosingDate")
    private String locationClosingDate;

    @JsonProperty
    @XStreamAlias("TimeZoneOffset")
    private String timeZoneOffset;

    @JsonProperty
    @XStreamAlias("CurrencyCode")
    private String currencyCode;

    @JsonProperty
    @XStreamAlias("LocationOpenForDeliveriesDate")
    private String locationOpenForDeliveriesDate;

    @JsonProperty
    @XStreamAlias("LocationManagerId")
    private String locationManagerId;

    @JsonProperty
    @XStreamAlias("LocationStatus")
    private String locationStatus;

    @JsonProperty
    @XStreamAlias("LocationClass")
    private String locationClass;

    @JsonProperty
    @XStreamAlias("LocationHierarchies")
    private LocationHierarchies locationHierarchies;

    @JsonProperty
    @XStreamAlias("LocationName")
    private String locationName;

    @JsonProperty
    @XStreamAlias("Latitude")
    private String latitude;

    @JsonProperty
    @XStreamAlias("Longitude")
    private String longitude;

    @JsonProperty
    @XStreamAlias("LocationDescription")
    private String locationDescription;

    @JsonProperty
    @XStreamAlias("LocationCategory")
    private String locationCategory;

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(final String locationId) {
        this.locationId = locationId;
    }

    public String getSapSiteCode() {
        return sapSiteCode; }

    public void setSapSiteCode(final String sapSiteCode) {
        this.sapSiteCode = sapSiteCode; }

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

    public String getTimeZoneOffset() {
        return timeZoneOffset;
    }

    public void setTimeZoneOffset(final String timeZoneOffset) {
        this.timeZoneOffset = timeZoneOffset;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(final String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getLocationOpenForDeliveriesDate() {
        return locationOpenForDeliveriesDate;
    }

    public void setLocationOpenForDeliveriesDate(final String locationOpenForDeliveriesDate) {
        this.locationOpenForDeliveriesDate = locationOpenForDeliveriesDate;
    }

    public String getLocationManagerId() {
        return locationManagerId;
    }

    public void setLocationManagerId(final String locationManagerId) {
        this.locationManagerId = locationManagerId;
    }

    public String getLocationStatus() {
        return locationStatus;
    }

    public void setLocationStatus(final String locationStatus) {
        this.locationStatus = locationStatus;
    }

    public String getLocationClass() {
        return locationClass;
    }

    public void setLocationClass(final String locationClass) {
        this.locationClass = locationClass;
    }

    public LocationHierarchies getLocationHierarchies() {
        return locationHierarchies;
    }

    public void setLocationHierarchies(final LocationHierarchies locationHierarchies) {
        this.locationHierarchies = locationHierarchies;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(final String locationName) {
        this.locationName = locationName;
    }

    public String getLatitude() {
        return latitude;
    }

    public void setLatitude(final String latitude) {
        this.latitude = latitude;
    }

    public String getLongitude() {
        return longitude;
    }

    public void setLongitude(final String longitude) {
        this.longitude = longitude;
    }

    public String getLocationDescription() {
        return locationDescription;
    }

    public void setLocationDescription(final String locationDescription) {
        this.locationDescription = locationDescription;
    }

    public String getLocationCategory() {
        return locationCategory;
    }

    public void setLocationCategory(final String locationCategory) {
        this.locationCategory = locationCategory;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final Location location = (Location) o;

        if (getLocationId() != null ? !getLocationId().equals(location.getLocationId()) : location.getLocationId() != null) {
            return false;
        }
        if (getLocationOpeningDate() != null ? !getLocationOpeningDate().equals(location.getLocationOpeningDate()) : location.getLocationOpeningDate() != null) {
            return false;
        }
        if (getLocationClosingDate() != null ? !getLocationClosingDate().equals(location.getLocationClosingDate()) : location.getLocationClosingDate() != null) {
            return false;
        }
        if (getTimeZoneOffset() != null ? !getTimeZoneOffset().equals(location.getTimeZoneOffset()) : location.getTimeZoneOffset() != null) {
            return false;
        }
        if (getCurrencyCode() != null ? !getCurrencyCode().equals(location.getCurrencyCode()) : location.getCurrencyCode() != null) {
            return false;
        }
        if (getLocationOpenForDeliveriesDate() != null ? !getLocationOpenForDeliveriesDate().equals(location.getLocationOpenForDeliveriesDate()) : location.getLocationOpenForDeliveriesDate() != null) {
            return false;
        }
        if (getLocationManagerId() != null ? !getLocationManagerId().equals(location.getLocationManagerId()) : location.getLocationManagerId() != null) {
            return false;
        }
        if (getLocationStatus() != null ? !getLocationStatus().equals(location.getLocationStatus()) : location.getLocationStatus() != null) {
            return false;
        }
        if (getLocationClass() != null ? !getLocationClass().equals(location.getLocationClass()) : location.getLocationClass() != null) {
            return false;
        }
        if (getLocationHierarchies() != null ? !getLocationHierarchies().equals(location.getLocationHierarchies()) : location.getLocationHierarchies() != null) {
            return false;
        }
        if (getLocationName() != null ? !getLocationName().equals(location.getLocationName()) : location.getLocationName() != null) {
            return false;
        }
        if (getLatitude() != null ? !getLatitude().equals(location.getLatitude()) : location.getLatitude() != null) {
            return false;
        }
        if (getLongitude() != null ? !getLongitude().equals(location.getLongitude()) : location.getLongitude() != null) {
            return false;
        }
        if (getLocationDescription() != null ? !getLocationDescription().equals(location.getLocationDescription()) : location.getLocationDescription() != null) {
            return false;
        }
        return getLocationCategory() != null ? getLocationCategory().equals(location.getLocationCategory()) : location.getLocationCategory() == null;
    }

    @Override
    public int hashCode() {
        int result = getLocationId() != null ? getLocationId().hashCode() : 0;
        result = 31 * result + (getLocationOpeningDate() != null ? getLocationOpeningDate().hashCode() : 0);
        result = 31 * result + (getLocationClosingDate() != null ? getLocationClosingDate().hashCode() : 0);
        result = 31 * result + (getTimeZoneOffset() != null ? getTimeZoneOffset().hashCode() : 0);
        result = 31 * result + (getCurrencyCode() != null ? getCurrencyCode().hashCode() : 0);
        result = 31 * result + (getLocationOpenForDeliveriesDate() != null ? getLocationOpenForDeliveriesDate().hashCode() : 0);
        result = 31 * result + (getLocationManagerId() != null ? getLocationManagerId().hashCode() : 0);
        result = 31 * result + (getLocationStatus() != null ? getLocationStatus().hashCode() : 0);
        result = 31 * result + (getLocationClass() != null ? getLocationClass().hashCode() : 0);
        result = 31 * result + (getLocationHierarchies() != null ? getLocationHierarchies().hashCode() : 0);
        result = 31 * result + (getLocationName() != null ? getLocationName().hashCode() : 0);
        result = 31 * result + (getLatitude() != null ? getLatitude().hashCode() : 0);
        result = 31 * result + (getLongitude() != null ? getLongitude().hashCode() : 0);
        result = 31 * result + (getLocationDescription() != null ? getLocationDescription().hashCode() : 0);
        result = 31 * result + (getLocationCategory() != null ? getLocationCategory().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "Location{"
                + "locationId='" + locationId + '\''
                + ", locationOpeningDate='" + locationOpeningDate + '\''
                + ", locationClosingDate='" + locationClosingDate + '\''
                + ", timeZoneOffset='" + timeZoneOffset + '\''
                + ", currencyCode='" + currencyCode + '\''
                + ", locationOpenForDeliveriesDate='" + locationOpenForDeliveriesDate + '\''
                + ", locationManagerId='" + locationManagerId + '\''
                + ", locationStatus='" + locationStatus + '\''
                + ", locationClass='" + locationClass + '\''
                + ", locationHierarchies=" + locationHierarchies
                + ", locationName='" + locationName + '\''
                + ", latitude='" + latitude + '\''
                + ", longitude='" + longitude + '\''
                + ", locationDescription='" + locationDescription + '\''
                + ", locationCategory='" + locationCategory + '\''
                + '}';
    }
}
