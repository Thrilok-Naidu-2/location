package com.marksandspencer.extractor.domain.persistence;

import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;


@Document(collection = "Location")
public class Location {
    @Id
    private String locationId;

    private String sapSiteCode;
    
    private LocalDate locationOpeningDate;

    private LocalDate locationClosingDate;

    private String timeZoneOffset;

    private String currencyCode;

    private LocalDate locationOpenForDeliveriesDate;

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

    private Instant lastUpdatedTimestamp;

    private List<String> roles;

    private List<String> deptNos;

    private List<String> lastNames;

    private String siteCat;

    private String legacyShortDesc;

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
        
    public LocalDate getLocationOpeningDate() {
        return locationOpeningDate;
    }

    public void setLocationOpeningDate(final LocalDate locationOpeningDate) {
        this.locationOpeningDate = locationOpeningDate;
    }

    public LocalDate getLocationClosingDate() {
        return locationClosingDate;
    }

    public void setLocationClosingDate(final LocalDate locationClosingDate) {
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

    public LocalDate getLocationOpenForDeliveriesDate() {
        return locationOpenForDeliveriesDate;
    }

    public void setLocationOpenForDeliveriesDate(final LocalDate locationOpenForDeliveriesDate) {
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

    public Instant getLastUpdatedTimestamp() {
        return lastUpdatedTimestamp;
    }

    public void setLastUpdatedTimestamp(final Instant lastUpdatedTimestamp) {
        this.lastUpdatedTimestamp = lastUpdatedTimestamp;
    }

    public String getRole(final int index) { return roles.get(index); }

    //Instantiates roles if null
    public void addRole(final String role) {
        if (roles == null) {
            roles = new ArrayList<>();
        }
        roles.add(role);
    }

    public void setRole(final int index, final String role) { roles.set(index, role); }

    public String getDeptNo(final int index) { return deptNos.get(index); }

    //Instantiates deptNos if null
    public void addDeptNo(final String deptNo) {
        if (deptNos == null) {
            deptNos = new ArrayList<>();
        }
        deptNos.add(deptNo);
    }

    public void setDeptNo(final int index, final String deptNo) { deptNos.set(index, deptNo); }

    public String getLastName(final int index) { return lastNames.get(index); }

    //Instantiates lastNames if null
    public void addLastName(final String lastName) {
        if (lastNames == null) {
            lastNames = new ArrayList<>();
        }
        lastNames.add(lastName);
    }

    public void setLastName(final int index, final String lastName) { deptNos.set(index, lastName); }

    public String getSiteCat() { return siteCat; }

    public void setSiteCat(final String siteCat) { this.siteCat = siteCat; }

    public String getLegacyShortDesc() { return legacyShortDesc; }

    public void setLegacyShortDesc(final String legacyShortDesc) { this.legacyShortDesc = legacyShortDesc; }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("locationId", locationId)
                .append("sapSiteCode", sapSiteCode)
                .append("locationOpeningDate", locationOpeningDate)
                .append("locationClosingDate", locationClosingDate)
                .append("timeZoneOffset", timeZoneOffset)
                .append("currencyCode", currencyCode)
                .append("locationOpenForDeliveriesDate", locationOpenForDeliveriesDate)
                .append("locationManagerId", locationManagerId)
                .append("locationStatus", locationStatus)
                .append("locationClass", locationClass)
                .append("locationName", locationName)
                .append("latitude", latitude)
                .append("longitude", longitude)
                .append("locationDescription", locationDescription)
                .append("telephone", telephone)
                .append("email", email)
                .append("address", address)
                .append("locationProfile", locationProfile)
                .append("locationCategory", locationCategory)
                .append("lastUpdatedTimestamp", lastUpdatedTimestamp)
                .toString();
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
