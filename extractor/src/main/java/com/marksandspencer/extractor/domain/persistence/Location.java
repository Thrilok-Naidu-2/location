package com.marksandspencer.extractor.domain.persistence;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.HashMap;
import java.util.Map;
import java.time.LocalDateTime;

@Document(collection = "Location")
public class Location {
    @Id
    private String locationId;

    private String sapSiteCode;
    
    private String locationOpeningDate;

    private String locationClosingDate;

    private String timeZoneOffset;

    private String currencyCode;

    private String locationOpenForDeliveriesDate;

    private String locationManagerId;

    private LocationStatus locationStatus;

    private String locationClass;

    private String locationName;

    private String latitude;

    private String longitude;

    private String locationDescription;

    private String telephone;

    private String email;

    private Address address;

    private Location.LocationProfile locationProfile;

    private Location.LocationCategory locationCategory;

    private LocalDateTime lastUpdatedTimestamp;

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

    public LocalDateTime getLastUpdatedTimestamp() {
        return lastUpdatedTimestamp;
    }

    public void setLastUpdatedTimestamp(final LocalDateTime lastUpdatedTimestamp) {
        this.lastUpdatedTimestamp = lastUpdatedTimestamp;
    }

    public boolean isMoreRecentThanLocation(final Location location) {
        LocalDateTime locationLastUpdatedTimestamp = location.getLastUpdatedTimestamp();
        return locationLastUpdatedTimestamp == null || lastUpdatedTimestamp.isAfter(location.getLastUpdatedTimestamp());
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
                + ", lastUpdatedTimestamp="
                + lastUpdatedTimestamp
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

        public String value() {
            return this.value;
        }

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

        public String value() {
            return this.value;
        }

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
