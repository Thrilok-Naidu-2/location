package com.marksandspencer.extractor.domain.persistence;

import org.apache.commons.lang.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Document(collection = "#{applicationConfig.getCollectionName()}")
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

    private String locationName;

    private String latitude;

    private String longitude;

    private String locationDescription;

    private Telephone telephone;

    private Location.Email email;

    private Address address;

    private Location.LocationProfile locationProfile;

    private Location.LocationCategory locationCategory;

    private Instant lastUpdatedTimestamp;

    private String siteCat;

    private String legacyShortDesc;

    private Facilities facilities;

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(final String locationId) {
        this.locationId = locationId;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(final String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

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

    public Telephone getTelephone() {
        return telephone;
    }

    public void setTelephone(final Telephone telephone) {
        this.telephone = telephone;
    }

    public Email getEmail() {
        return email;
    }

    public void setEmail(final Email email) {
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

    public String getSiteCat() {
        return siteCat;
    }

    public void setSiteCat(final String siteCat) {
        this.siteCat = siteCat;
    }

    public String getLegacyShortDesc() {
        return legacyShortDesc;
    }

    public void setLegacyShortDesc(final String legacyShortDesc) {
        this.legacyShortDesc = legacyShortDesc;
    }

    public Facilities getFacilities() {
        return facilities;
    }

    public void setFacilities(final Facilities facilities) {
        this.facilities = facilities;
    }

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
            for (Location.LocationCategory c : values()) {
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
            for (Location.LocationProfile c : values()) {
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

    public enum ContactLocationType {
        OFFICE_PHONE_1("Office1"),
        OFFICE_PHONE_2("Office2"),
        REGIONAL_OFFICE("RegionalOffice"),
        HEAD_OFFICE("HeadOffice");

        private static final Map<String, ContactLocationType> CONSTANTS = new HashMap<String, ContactLocationType>();

        private final String value;

        static {
            for (ContactLocationType c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        private ContactLocationType(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        public String value() {
            return this.value;
        }

        public static ContactLocationType fromValue(final String value) {
            final ContactLocationType constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }
    }

    public enum LegacyValues {
        LEGACY_DEPT_NO("ZSIT"),
        LEGACY_ROLE("Z2");

        private static final Map<String, LegacyValues> CONSTANTS = new HashMap<String, LegacyValues>();

        private final String value;

        static {
            for (Location.LegacyValues c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        private LegacyValues(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        public String value() {
            return this.value;
        }

        public static Location.LegacyValues fromValue(final String value) {
            final Location.LegacyValues constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }
    }


    public static class Email {

        private String emailAddress;

        private ContactLocationType emailType;

        public String getEmailAddress() {
            return emailAddress;
        }

        public void setEmailAddress(final String emailAddress) {
            this.emailAddress = emailAddress;
        }

        public ContactLocationType getEmailType() {
            return emailType;
        }

        public void setEmailType(final ContactLocationType emailType) {
            this.emailType = emailType;
        }

        @Override
        public String toString() {
            return "Email{"
                    + "emailAddress='" + emailAddress
                    + '\'' + ", emailType=" + emailType
                    + '}';
        }
    }
}
