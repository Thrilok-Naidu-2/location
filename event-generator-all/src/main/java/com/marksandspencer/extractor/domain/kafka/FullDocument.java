package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.Address;
import com.marksandspencer.extractor.domain.Email;
import com.marksandspencer.extractor.domain.Facilities;
import com.marksandspencer.extractor.domain.LocationStatus;
import com.marksandspencer.extractor.domain.StockMaintainIndicator;
import com.marksandspencer.extractor.domain.Telephone;
import com.marksandspencer.extractor.utils.CustomLocalDateEpochDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class FullDocument {

    @JsonProperty("_id")
    private String locationId;

    @JsonProperty
    private String sapSiteCode;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate locationOpeningDate;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate locationClosingDate;

    @JsonProperty
    private String timeZoneOffset;

    @JsonProperty
    private String currencyCode;

    @JsonProperty
    private String language;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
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
    private Email email;

    @JsonProperty
    private Address address;

    @JsonProperty
    private String locationProfile;

    @JsonProperty
    private String locationCategory;

    @JsonProperty
    private Instant lastUpdatedSource;

    @JsonProperty
    private String siteCat;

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

    @JsonProperty
    private String hfssFlag;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateEpochDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate hfssDate;

    @JsonProperty("messageId")
    private String messageId;

    @JsonProperty
    private String operatorId;

    @JsonProperty("offset")
    private String offset;

    @JsonProperty
    private Instant lastUpdated;

    @JsonProperty
    private String cHType;

    @JsonProperty
    private String foodType;

    @JsonProperty
    private String locationType;

    @JsonProperty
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

    public String getLocationCategory() {
        return locationCategory;
    }

    public void setLocationCategory(final String locationCategory) {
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

    public String getLocationProfile() {
        return locationProfile;
    }

    public void setLocationProfile(String locationProfile) {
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

    public String getcHType() {
        return cHType;
    }

    public void setcHType(final String cHType) {
        this.cHType = cHType;
    }

    public String getFoodType() {
        return foodType;
    }

    public void setFoodType(String foodType) {
        this.foodType = foodType;
    }

    public String getLocationType() {
        return locationType;
    }

    public void setLocationType(String locationType) {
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
}
