package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class Location {
    @Id
    private String locationId;

    @Indexed(name = "sapSiteCode_index", background = true)
    private String sapSiteCode;

    private LocalDate locationOpeningDate;

    private LocalDate locationClosingDate;

    private String timeZoneOffset;

    private String currencyCode;

    private String language;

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

    private LocationEnums.LocationProfile locationProfile;

    private LocationEnums.LocationCategory locationCategory;

    private Instant lastUpdatedSource;

    private String siteCat;

    private String legacyShortDesc;

    private Facilities facilities;

    private String salesOrganisation;

    private String distributionChannel;

    private String priceList;

    private String hfssFlag;

    private LocalDate hfssDate;

    private String messageId;

    private String operatorId;

    private String offset;

    @LastModifiedDate
    private Instant lastUpdated;

    private LocationEnums.CHType cHType;

    private LocationEnums.FoodType foodType;

    private LocationEnums.LocationType locationType;

    private List<StockMaintainIndicator> stockMaintainInd;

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

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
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

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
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

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(final String offset) {
        this.offset = offset;
    }

    public String getOperatorId() {
        return operatorId;
    }

    public void setOperatorId(String operatorId) {
        this.operatorId = operatorId;
    }

    public LocationEnums.CHType getcHType() {
        return cHType;
    }

    public void setcHType(final LocationEnums.CHType cHType) {
        this.cHType = cHType;
    }

    public LocationEnums.FoodType getFoodType() {
        return foodType;
    }

    public void setFoodType(LocationEnums.FoodType foodType) {
        this.foodType = foodType;
    }

    public LocationEnums.LocationType getLocationType() {
        return locationType;
    }

    public void setLocationType(LocationEnums.LocationType locationType) {
        this.locationType = locationType;
    }

    public List<StockMaintainIndicator> getStockMaintainInd() {
        return stockMaintainInd;
    }

    public void setStockMaintainInd(final List<StockMaintainIndicator> stockMaintainInd) {
        this.stockMaintainInd = stockMaintainInd;
    }

    public String getHfssFlag() {
        return hfssFlag;
    }

    public void setHfssFlag(String hfssFlag) {
        this.hfssFlag = hfssFlag;
    }

    public LocalDate getHfssDate() {
        return hfssDate;
    }

    public void setHfssDate(LocalDate hfssDate) {
        this.hfssDate = hfssDate;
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
                .append("language", language)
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
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("messageId", messageId)
                .append("salesOrganisation", salesOrganisation)
                .append("distributionChannel", distributionChannel)
                .append("priceList", priceList)
                .append("hfssFlag", hfssFlag)
                .append("hfssDate", hfssDate)
                .append("operatorId", operatorId)
                .append("cHType", cHType)
                .append("foodType", foodType)
                .append("locationType", locationType)
                .append("stockMaintainInd", stockMaintainInd)
                .toString();
    }

    public static class Email {

        private String emailAddress;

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
    }
}
