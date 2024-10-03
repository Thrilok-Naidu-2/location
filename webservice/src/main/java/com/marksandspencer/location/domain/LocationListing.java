package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.annotation.JsonRootName;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * This LocationListing object contains a few key attributes from the main Location object.
 * It is used for quick reference or summaries by the users.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "locationId",
        "locationName",
        "locationDescription",
        "legacyShortDesc",
        "sapSiteCode",
        "salesOrganisation",
        "locationType"
        })
@JsonRootName(value = "listing")
public class LocationListing {

    @JsonProperty
    @Schema(description = "A physical location that has the ability to hold stock. 13 digits to cover to Global Location Numbers. Mapping concatenation of I005/Site/IntlLocNo1, IntlLocNo2, IntLocNoInd")
    private String locationId;

    @JsonProperty
    @Schema(description = "Recognised name of Location. Mapping I005/Site/Contacts/SupplierName")
    private String locationName;

    @JsonProperty
    @Schema(description = "Optional description. Mapping I005/Site/Contacts/SupplierAliasName")
    private String locationDescription;

    @JsonProperty
    @Schema(description = "Three char legacy depot location code - ONLY to be used by legacy. Mapping I005/Site/Customer/LastName where I005/Site/Customer/DeptNo = ZSIT and I005/Site/Customer/Role = Z2 and I005/Site/sitecategory = A.")
    private String legacyShortDesc;

    @JsonProperty
    @Schema(description = "Legacy site ID from SAP for applications not able to build GLN. Mapping of I005/Site/Site\"")
    private String sapSiteCode;

    @JsonProperty
    @Schema(description = "Defines the company code that the site is assigned to for accounting. Map from I0005/Site/SalesOrg")
    private String salesOrganisation;

    @JsonProperty
    @Schema(description = "Defines the type/name of location. From I0005/site/LocationType - where 01=Ambient Only DC, 02=BP Store, 03=Cafe, 04=Catering Facility, 05=Chilled & Ambient, 06=Computer Centre, 07=Consolidation DC, 08=Consolidation Store, 09=E-Comm, 10=Food Part in Outlet,"
            + "11=Food Sample, 12=Frn Partner Country, 13=Frn Prtn Full Line, 14=Frn Prtn Simply Food, 15=Frozen DC, 16=Full Line, 17=Head Office, 18=Home Store, 19=Hong Kong Store, 20=Intern'l DC (Export), 21=Ireland - Full Line, 22=Ireland - Simply Fd, 23=MOTO (Simply Food), 24=NDC,"
            + "25=Outlet Part - GM, 26=Outlet Store, 27=Satellite, 28=Simply Food, 29=SSP Air (Simply), 30=SSP Rail (Simply), 31=Warehouse, 32=IT Operations, 33=Store Test Rig, 34=Mail Order, 35=Regional Centre, 36=GM Sample, 37=Temp No. Stores Fin, 38=Event, 39=Closed, 40=SSP Hospitals,"
            + "41=China Store, 42=India Store, 43=Intl Franch Warehous, 44=Overseas DC, 45=Reprocessor, 46=Deli, 47=In-store Cafe, 48=Restaurant, 49=Kitchen, 50=Hot Food on the Move, 51=Hot Food on Move POD, 52=France - Full Line, 53=Per Una DC, 54=Outlets Only DC, 55=International Store,"
            + "56=NL - Full Line, 57=WH Smith, 58=Compass UK, 59=Relay France, 60=NS Stations, 61=Gift Card Partner, 62=BP Netherlands, 63=FSV Locations, 65=S.F.H Invest, 67=M&S Belgium, 68=Tourvest Inflight, 69=WH Smith High Street, 70=WHS Travel Stores, 71=Ocado Limited, 99=POS Retail Ref")
    private LocationEnums.LocationType locationType;

    public LocationListing() {
    }

    public LocationListing(final String locationId, final String locationName, final String description) {
        this.locationId = locationId;
        this.locationName = locationName;
        this.locationDescription = description;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(final String locationId) {
        this.locationId = locationId;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(final String locationName) {
        this.locationName = locationName;
    }

    public String getLocationDescription() {
        return locationDescription;
    }

    public void setLocationDescription(final String description) {
        this.locationDescription = description;
    }

    public String getLegacyShortDesc() {
        return legacyShortDesc;
    }

    public void setLegacyShortDesc(String legacyShortDesc) {
        this.legacyShortDesc = legacyShortDesc;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public String getSalesOrganisation() {
        return salesOrganisation;
    }

    public void setSalesOrganisation(String salesOrganisation) {
        this.salesOrganisation = salesOrganisation;
    }

    public LocationEnums.LocationType getLocationType() {
        return locationType;
    }

    public void setLocationType(LocationEnums.LocationType locationType) {
        this.locationType = locationType;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final LocationListing that = (LocationListing) o;

        if (getLocationId() != null ? !getLocationId().equals(that.getLocationId()) : that.getLocationId() != null) {
            return false;
        }
        if (getLocationName() != null ? !getLocationName().equals(that.getLocationName()) : that.getLocationName() != null) {
            return false;
        }
        if (getLocationDescription() != null ? !getLocationDescription().equals(that.getLocationDescription()) : that.getLocationDescription() != null) {
            return false;
        }
        if (getLegacyShortDesc() != null ? !getLegacyShortDesc().equals(that.getLegacyShortDesc()) : that.getLegacyShortDesc() != null) {
            return false;
        }
        if (getSalesOrganisation() != null ? !getSalesOrganisation().equals(that.getSalesOrganisation()) : that.getSalesOrganisation() != null) {
            return false;
        }
        if (getSapSiteCode() != null ? !getSapSiteCode().equals(that.getSapSiteCode()) : that.getSapSiteCode() != null) {
            return false;
        }
        return getLocationType() != null ? getLocationType().equals(that.getLocationType()) : that.getLocationType() == null;
    }

    @Override
    public int hashCode() {
        int result = getLocationId() != null ? getLocationId().hashCode() : 0;
        result = 31 * result + (getLocationName() != null ? getLocationName().hashCode() : 0);
        result = 31 * result + (getLocationDescription() != null ? getLocationDescription().hashCode() : 0);
        result = 31 * result + (getLegacyShortDesc() != null ? getLegacyShortDesc().hashCode() : 0);
        result = 31 * result + (getSapSiteCode() != null ? getSapSiteCode().hashCode() : 0);
        result = 31 * result + (getSalesOrganisation() != null ? getSalesOrganisation().hashCode() : 0);
        result = 31 * result + (getLocationType() != null ? getLocationType().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "LocationListing{"
                + "locationId='" + locationId + '\''
                + ", locationName='" + locationName + '\''
                + ", locationDescription='" + locationDescription + '\''
                + ", legacyShortDesc='" + legacyShortDesc + '\''
                + ", sapSiteCode='" + sapSiteCode + '\''
                + ", salesOrganisation='" + salesOrganisation + '\''
                + ", locationType='" + locationType + '\''
                + '}';
    }
}
