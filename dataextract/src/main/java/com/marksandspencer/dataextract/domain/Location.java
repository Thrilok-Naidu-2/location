package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonValue;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;
import java.util.HashMap;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "locationId",
        "sapSiteCode",
        "locationDescription",
        "locationName",
        "telephone",
        "email",
        "address",
        "locationProfile",
        "locationCategory",
        "locationClass",
        "currencyCode",
        "longitude",
        "latitude",
        "locationManagerId",
        "locationOpeningDate",
        "locationOpenForDeliveriesDate",
        "locationClosingDate",
        "timeZoneOffset",
        "locationStatus"
        })
@XmlType(propOrder = {
        "locationId",
        "sapSiteCode",
        "locationDescription",
        "locationName",
        "telephone",
        "email",
        "address",
        "locationProfile",
        "locationCategory",
        "locationClass",
        "currencyCode",
        "longitude",
        "latitude",
        "locationManagerId",
        "locationOpeningDate",
        "locationOpenForDeliveriesDate",
        "locationClosingDate",
        "timeZoneOffset",
        "locationStatus"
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
    private LocationStatus locationStatus;

    @JsonProperty
    @XStreamAlias("LocationClass")
    private String locationClass;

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
    @XStreamAlias("telephone")
    private String telephone;

    @JsonProperty
    @XStreamAlias("email")
    private String email;

    @JsonProperty
    @XStreamAlias("address")
    private Address address;

    @JsonProperty
    @XStreamAlias("locationProfile")
    private Location.LocationProfile locationProfile;

    @JsonProperty
    @XStreamAlias("LocationCategory")
    private Location.LocationCategory locationCategory;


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

    public String getLocationClass() {
        return locationClass;
    }

    public void setLocationClass(final String locationClass) {
        this.locationClass = locationClass;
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

    public LocationCategory getLocationCategory() {
        return locationCategory;
    }

    public void setLocationCategory(final LocationCategory locationCategory) {
        this.locationCategory = locationCategory;
    }

    public LocationStatus getLocationStatus() {
        return locationStatus;
    }

    public void setLocationStatus(final LocationStatus locationStatus) {
        this.locationStatus = locationStatus;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(final String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(final Address address) {
        this.address = address;
    }

    public LocationProfile getLocationProfile() {
        return locationProfile;
    }

    public void setLocationProfile(final LocationProfile locationProfile) {
        this.locationProfile = locationProfile;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final Location location = (Location) o;

        return new EqualsBuilder()
                .append(locationId, location.locationId)
                .append(locationOpeningDate, location.locationOpeningDate)
                .append(locationClosingDate, location.locationClosingDate)
                .append(timeZoneOffset, location.timeZoneOffset)
                .append(currencyCode, location.currencyCode)
                .append(locationOpenForDeliveriesDate, location.locationOpenForDeliveriesDate)
                .append(locationManagerId, location.locationManagerId)
                .append(locationStatus, location.locationStatus)
                .append(locationClass, location.locationClass)
                .append(locationName, location.locationName)
                .append(latitude, location.latitude)
                .append(longitude, location.longitude)
                .append(locationDescription, location.locationDescription)
                .append(locationCategory, location.locationCategory)
                .append(telephone, location.telephone)
                .append(email, location.email)
                .append(address, location.address)
                .append(locationProfile, location.locationProfile)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locationId)
                .append(locationOpeningDate)
                .append(locationClosingDate)
                .append(timeZoneOffset)
                .append(currencyCode)
                .append(locationOpenForDeliveriesDate)
                .append(locationManagerId)
                .append(locationStatus)
                .append(locationClass)
                .append(locationName)
                .append(latitude)
                .append(longitude)
                .append(locationDescription)
                .append(locationCategory)
                .append(telephone)
                .append(email)
                .append(address)
                .append(locationProfile)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Location{"
                + "locationId='" + locationId
                + '\''
                + ", locationOpeningDate='"
                + locationOpeningDate
                + '\''
                + ", locationClosingDate='"
                + locationClosingDate
                + '\''
                + ", timeZoneOffset='"
                + timeZoneOffset
                + '\''
                + ", currencyCode='"
                + currencyCode
                + '\''
                + ", locationOpenForDeliveriesDate='"
                + locationOpenForDeliveriesDate
                + '\''
                + ", locationManagerId='"
                + locationManagerId
                + '\''
                + ", locationStatus="
                + locationStatus
                + ", locationClass='"
                + locationClass
                + '\''
                + ", locationName='"
                + locationName
                + '\''
                + ", latitude='"
                + latitude
                + '\''
                + ", longitude='"
                + longitude
                + '\''
                + ", locationDescription='"
                + locationDescription
                + '\''
                + ", locationCategory='"
                + locationCategory
                + '\''
                + ", telephone='"
                + telephone
                + '\''
                + ", email='"
                + email
                + '\''
                + ", address="
                + address
                + ", locationProfile="
                + locationProfile
                + '}';
    }

    public enum LocationCategory {

        STORE("Store"),
        DISTRIBUTION_CENTER("Distribution_Center");

        private final String value;
        private static final Map<String, Location.LocationCategory> CONSTANTS = new HashMap<String, Location.LocationCategory>();

        static {
            for (Location.LocationCategory c: values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        private LocationCategory(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }

        @JsonCreator
        public static Location.LocationCategory fromValue(final String value) {
            final Location.LocationCategory constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

    }

    public enum LocationProfile {

        M_S_STORES("M_S_Stores"),
        M_S_DISTRIBUTION_CENTRES("M_S_Distribution_Centres"),
        PARTNER_STORES("Partner_Stores"),
        DUMMY_STORES_M_S("Dummy_Stores_M_S"),
        DO_NOT_USE("Do_Not_Use"),
        PARTNER_DC("Partner_DC"),
        FSV_LOCATIONS("FSV_Locations");

        private static final Map<String, LocationProfile> CONSTANTS = new HashMap<String, LocationProfile>();

        private final String value;


        static {
            for (Location.LocationProfile c: values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        private LocationProfile(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }

        @JsonCreator
        public static Location.LocationProfile fromValue(final String value) {
            final Location.LocationProfile constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

    }
}
