package com.marksandspencer.dataextract.domain;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;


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
        "currencyCode",
        "longitude",
        "latitude",
        "locationManagerId",
        "locationOpeningDate",
        "locationOpenForDeliveriesDate",
        "locationClosingDate",
        "timeZoneOffset",
        "locationStatus",
        "legacyShortDesc",
        "facilities",
        "salesOrganisation",
        "distributionChannel",
        "priceList"
        })
@Document(collection = "#{applicationConfig.getCollectionName()}")
public class Location {

    @JsonProperty
    @Id
    private String locationId;

    @JsonProperty
    private String sapSiteCode;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate locationOpeningDate;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate locationClosingDate;

    @JsonProperty
    private String timeZoneOffset;

    @JsonProperty
    private String currencyCode;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate locationOpenForDeliveriesDate;

    @JsonProperty
    private String locationManagerId;

    @JsonProperty
    private LocationStatus locationStatus;

    @JsonProperty
    private String locationName;

    @JsonProperty
    private String latitude;

    @JsonProperty
    private String longitude;

    @JsonProperty
    private String locationDescription;

    @JsonProperty
    private Telephone telephone;

    @JsonProperty
    private Location.Email email;

    @JsonProperty
    private Address address;

    @JsonProperty
    private LocationEnums.LocationProfile locationProfile;

    @JsonProperty
    private LocationEnums.LocationCategory locationCategory;

    @JsonProperty
    private String legacyShortDesc;

    @JsonProperty
    private Facilities facilities;

    @JsonProperty
    private String salesOrganisation;

    @JsonProperty
    private String distributionChannel;

    @JsonProperty
    private String priceList;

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

    public LocationEnums.LocationCategory getLocationCategory() {
        return locationCategory;
    }

    public void setLocationCategory(final LocationEnums.LocationCategory locationCategory) {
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

    public LocationEnums.LocationProfile getLocationProfile() {
        return locationProfile;
    }

    public void setLocationProfile(final LocationEnums.LocationProfile locationProfile) {
        this.locationProfile = locationProfile;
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

    public String getSalesOrganisation() {
        return salesOrganisation;
    }

    public void setSalesOrganisation(String salesOrganisation) {
        this.salesOrganisation = salesOrganisation;
    }

    public String getDistributionChannel() {
        return distributionChannel;
    }

    public void setDistributionChannel(String distributionChannel) {
        this.distributionChannel = distributionChannel;
    }

    public String getPriceList() {
        return priceList;
    }

    public void setPriceList(String priceList) {
        this.priceList = priceList;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final Location location = (Location) o;

        return new EqualsBuilder()
                .append(locationId, location.locationId)
                .append(sapSiteCode, location.sapSiteCode)
                .append(locationOpeningDate, location.locationOpeningDate)
                .append(locationClosingDate, location.locationClosingDate)
                .append(timeZoneOffset, location.timeZoneOffset)
                .append(currencyCode, location.currencyCode)
                .append(locationOpenForDeliveriesDate, location.locationOpenForDeliveriesDate)
                .append(locationManagerId, location.locationManagerId)
                .append(locationStatus, location.locationStatus)
                .append(locationName, location.locationName)
                .append(latitude, location.latitude)
                .append(longitude, location.longitude)
                .append(locationDescription, location.locationDescription)
                .append(locationCategory, location.locationCategory)
                .append(telephone, location.telephone)
                .append(email, location.email)
                .append(address, location.address)
                .append(locationProfile, location.locationProfile)
                .append(legacyShortDesc, location.legacyShortDesc)
                .append(facilities, location.facilities)
                .append(salesOrganisation, location.salesOrganisation)
                .append(distributionChannel, location.distributionChannel)
                .append(priceList, location.priceList)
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
                .append(locationName)
                .append(latitude)
                .append(longitude)
                .append(locationDescription)
                .append(locationCategory)
                .append(telephone)
                .append(email)
                .append(address)
                .append(locationProfile)
                .append(legacyShortDesc)
                .append(facilities)
                .append(salesOrganisation)
                .append(distributionChannel)
                .append(priceList)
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
                + '\''
                + ", locationProfile="
                + locationProfile
                + '\''
                + ", legacyShortDesc="
                + legacyShortDesc
                + '\''
                + ", facilities="
                + facilities
                + '\''
                + ", salesOrganisation="
                + salesOrganisation
                + ", distributionChannel="
                + distributionChannel
                + '\''
                + ", priceList="
                + priceList
                + '}';
    }

    public static class Email {

        @JsonProperty
        private String emailAddress;

        @JsonProperty
        private LocationEnums.ContactLocationType emailType;

        public String getEmailAddress() {
            return emailAddress;
        }

        public void setEmailAddress(final String emailAddress) {
            this.emailAddress = emailAddress;
        }

        public LocationEnums.ContactLocationType getEmailType() {
            return emailType;
        }

        public void setEmailType(final LocationEnums.ContactLocationType emailType) {
            this.emailType = emailType;
        }

        @Override
        public String toString() {
            return "Email{"
                    + "emailAddress='" + emailAddress
                    + '\'' + ", emailType=" + emailType
                    + '}';
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

            final Email email = (Email) o;

            return new EqualsBuilder()
                    .append(emailAddress, email.emailAddress)
                    .append(emailType, email.emailType)
                    .isEquals();
        }
    }
}
