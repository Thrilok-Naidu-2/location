package com.marksandspencer.location.domain.location.times.ui;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@JsonPropertyOrder({
        "locationId",
        "sapSiteCode",
        "locationName",
        "facilities",
        "services",
        "hourTypes"
        })
@Document(collection = "#{@applicationConfig.getLocationTimesUICollection() }")
public class LocationTimesUI {

    @JsonProperty
    @Id
    @Schema(description = "A physical location that has the ability to hold stock. 13 digits to cover to Global Location Numbers. Mapping concatenation of I005/Site/IntlLocNo1, IntlLocNo2, IntLocNoInd")
    private String locationId;

    @JsonProperty
    @Schema(description = "Legacy site ID from SAP for applications not able to build GLN. Mapping of I005/Site/Site")
    private String sapSiteCode;

    @JsonProperty
    @Schema(description = "Recognised name of Location. Mapping I005/Site/Contacts/SupplierName")
    private String locationName;

    @JsonProperty
    private List<FacilitiesUI> facilities;

    @JsonProperty
    private List<Service> services;

    @JsonProperty
    private List<HourTypes> hourTypes;

    private boolean isBank;

    private boolean isStore;


    public LocationTimesUI(final String locationId, final String sapSiteCode, final String locationName, final List<FacilitiesUI> facilities, final List<Service> services, final List<HourTypes> hourTypes) {
        this.locationId = locationId;
        this.sapSiteCode = sapSiteCode;
        this.locationName = locationName;
        this.facilities = facilities;
        this.services = services;
        this.hourTypes = hourTypes;
    }

    public LocationTimesUI() {
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public List<FacilitiesUI> getFacilities() {
        return facilities;
    }

    public void setFacilities(List<FacilitiesUI> facilities) {
        this.facilities = facilities;
    }

    public List<Service> getServices() {
        return services;
    }

    public void setServices(List<Service> services) {
        this.services = services;
    }

    public List<HourTypes> getHourTypes() {
        return hourTypes;
    }

    public void setHourTypes(List<HourTypes> hourTypes) {
        this.hourTypes = hourTypes;
    }

    public boolean isBank() {
        return isBank;
    }

    public void setBank(boolean bank) {
        isBank = bank;
    }

    public boolean isStore() {
        return isStore;
    }

    public void setStore(boolean store) {
        isStore = store;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final LocationTimesUI that = (LocationTimesUI) o;

        return new EqualsBuilder()
                .append(locationId, that.locationId)
                .append(sapSiteCode, that.sapSiteCode)
                .append(locationName, that.locationName)
                .append(facilities, that.facilities)
                .append(services, that.services)
                .append(hourTypes, that.hourTypes)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locationId)
                .append(sapSiteCode)
                .append(locationName)
                .append(facilities)
                .append(services)
                .append(hourTypes)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("locationId", locationId)
                .append("sapSiteCode", sapSiteCode)
                .append("locationName", locationName)
                .append("facilities", facilities)
                .append("services", services)
                .append("hourTypes", hourTypes)
                .toString();
    }
}
