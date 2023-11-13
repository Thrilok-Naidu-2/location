package com.marksandspencer.location.domain;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.location.domain.wrappers.StockMaintainIndicator;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;


/**
 * This is the main Location object.
 * It interacts with the MongoDB in the collection named in the @Document attribute.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "locationId",
        "sapSiteCode",
        "locationDescription",
        "locationName",
        "legacyShortDesc",
        "telephone",
        "email",
        "address",
        "locationProfile",
        "locationCategory",
        "currencyCode",
        "language",
        "longitude",
        "latitude",
        "locationManagerId",
        "locationOpeningDate",
        "locationOpenForDeliveriesDate",
        "locationClosingDate",
        "timeZoneOffset",
        "salesOrganisation",
        "distributionChannel",
        "priceList",
        "hfssFlag" ,
        "hfssDate" ,
        "operatorId",
        "locationStatus",
        "facilities",
        "cHType",
        "foodType",
        "locationType",
		"stockMaintainInd"
        })
@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class Location {

    @JsonProperty
    @Id
    @Schema(description = "A physical location that has the ability to hold stock. 13 digits to cover to Global Location Numbers. Mapping concatenation of I005/Site/IntlLocNo1, IntlLocNo2, IntLocNoInd")
    private String locationId;

    @JsonProperty
    @Schema(description = "Legacy site ID from SAP for applications not able to build GLN. Mapping of I005/Site/Site")
    private String sapSiteCode;

    @JsonProperty
    @Schema(description = "When the location is operational. Mapping of I005/Site/OpeningDate")
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate locationOpeningDate;

    @JsonProperty
    @Schema(description = "Closing Date. Mapping of I005/Site/ClosingDate")
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate locationClosingDate;

    @JsonProperty
    private String timeZoneOffset;

    @JsonProperty
    @Schema(description = "ISO currency definition 3 digits. Mapping I005/Site/POS/POSCurrency")
    private String currencyCode;

    @JsonProperty
    @Schema(description = "Language ISO used for Communication or Description. Mapping I0005 Site.Contacts.LangKey and using mapping table M030")
    private String language;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate locationOpenForDeliveriesDate;

    @JsonProperty
    private String locationManagerId;

    @JsonProperty
    @Schema(description = "The status of the site (BlockingReason in SAP)")
    private LocationStatus locationStatus;

    @JsonProperty
    @Schema(description = "Recognised name of Location. Mapping I005/Site/Contacts/SupplierName")
    private String locationName;

    @JsonProperty
    @Schema(description = "Latitude location of the defined building. Latitude field is DD.MM.SS.X Where DD is Degrees and can have values 00 to 90. Where MM is minutes and can have values 00 to 59. Where SS is seconds and can have values 00 to 59. Where X is direction and can have values N or S to represent north and south. Mapping I005/Site/SiteLatitude")
    private String latitude;

    @JsonProperty
    @Schema(description = "Longitude location reference of a site or position. Longitude field is DDD.MM.SS.X, Where DDD is Degrees and can have values 00 to 180. Where MM is minutes and can have values 00 to 59. Where SS is seconds and can have values 00 to 59.Where X is direction and can have values E, W to represent east, and west. Mapping I005/Site/SiteLongitude")
    private String longitude;

    @JsonProperty
    @Schema(description = "Optional description. Mapping I005/Site/Contacts/SupplierAliasName")
    private String locationDescription;

    @JsonProperty
    private Telephone telephone;

    @JsonProperty
    private Email email;

    @JsonProperty
    private Address address;

    @JsonProperty
    @Schema(description = "Defines whether the location is Franchise or MnS. Mapping of I005/Site/SiteProfile and mapping to enum types")
    private LocationEnums.LocationProfile locationProfile;

    @JsonProperty
    @Schema(description = "DistributionCentre or Store. Mapping of I005/Site/SiteCategory and mapping to enum types. A=Store, B=DistributionCentre")
    private LocationEnums.LocationCategory locationCategory;

    @JsonProperty
    @Schema(description = "Three char legacy depot location code - ONLY to be used by legacy. Mapping I005/Site/Customer/LastName where I005/Site/Customer/DeptNo = ZSIT and I005/Site/Customer/Role = Z2 and I005/Site/sitecategory = A.")
    private String legacyShortDesc;

    @JsonProperty
    @Schema(description = "Defines facilities on the location such has car park, toilets, bakery etc")
    private Facilities facilities;

    @JsonProperty
    @Schema(description = "Defines the company code that the site is assigned to for accounting. Map from I0005/Site/SalesOrg")
    private String salesOrganisation;

    @JsonProperty
    @Schema(description = "Defines the channel within the company. We use 01 for mainchain, 02 for wholesale, 03 for ecom/direct, 04 internal distr, 05 outlet.  Map from I0005/Site/DistrChannel")
    private String distributionChannel;

    @JsonProperty
    @Schema(description = "Defines the price list the location is associated with. Map from first I0005/Site/ArticleGroup/ItemPriceListType in xml")
    private String priceList;

    @JsonProperty
    @Schema(description = "Defines HFSS Flag for the site. Mark it as Y if the flag contains Value X. Map from I0005/Site/HFSSFlag in xml")
    private String hfssFlag;

    @JsonProperty
    @Schema(description = "Defines the date from which HFSS flag is being set for the site. Map from I0005/Site/HFSSDate in xml")
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate hfssDate;

    @JsonProperty
    @Schema(description = "This is the operator of the site. Not well maintained in SAP ECC, and therefore optional. In the Customer segment Customer/Partner/PartnerFuncCode = 'ZO', take the value Customer/Partner/PartnerNo which is a single Character. Use the single Char and M029, to find the operatorID e.g. G = N0100007 ")
    private String operatorId;

    @JsonProperty
    @Schema(description = "defines the type of location for CH. Heavily A&R bias at the moment. i0005/site/SiteTypePriority/LocationTypeId.0001=3rdPartyDC\n" +
            "0002=FsvSupplier\n" +
            "0003=ConStore\n" +
            "0004=DirectSupplier\n" +
            "0005=ECommStore\n" +
            "0006=EComDC\n" +
            "0007=HoldingCentre\n" +
            "0008=InternationalCMStore\n" +
            "0009=InternationalDC\n" +
            "0010=InternationalWholesaleStore\n" +
            "0011=NationalDC\n" +
            "0012=OutletDC\n" +
            "0013=OutletStore\n" +
            "0014=RegionalDC\n" +
            "0015=MainchainStore\n" +
            "0016=InternationalWholesaleAccount\n" +
            "0017=InternationalCrossDock\n" +
            "0018=Port\n" +
            "0019=FoodsSite\n" +
            "0020=InternationalHub ")
    private LocationEnums.CHType cHType;

    @JsonProperty
    @Schema(description = "From I0005/site/StoreTypeCode - where R=tradingStore, C=nonTradingStore, B=chilledAndAmbientDC, S=frozenDC, T=longLifeDC, I=exportDC - else drop the field")
    private LocationEnums.FoodType foodType;

    @JsonProperty
    @Schema(description = "Defines the type/name of location. From I0005/site/LocationType - where 01=Ambient Only DC, 02=BP Store, 03=Cafe, 04=Catering Facility, 05=Chilled & Ambient, 06=Computer Centre, 07=Consolidation DC, 08=Consolidation Store, 09=E-Comm, 10=Food Part in Outlet, 11=Food Sample, 12=Frn Partner Country, 13=Frn Prtn Full Line, 14=Frn Prtn Simply Food, 15=Frozen DC, 16=Full Line, 17=Head Office, 18=Home Store, 19=Hong Kong Store, 20=Intern'l DC (Export), 21=Ireland - Full Line, 22=Ireland - Simply Fd, 23=MOTO (Simply Food), 24=NDC, 25=Outlet Part - GM, 26=Outlet Store, 27=Satellite, 28=Simply Food, 29=SSP Air (Simply), 30=SSP Rail (Simply), 31=Warehouse, 32=IT Operations, 33=Store Test Rig, 34=Mail Order, 35=Regional Centre, 36=GM Sample, 37=Temp No. Stores Fin, 38=Event, 39=Closed, 40=SSP Hospitals, 41=China Store, 42=India Store, 43=Intl Franch Warehous, 44=Overseas DC, 45=Reprocessor, 46=Deli, 47=In-store Cafe, 48=Restaurant, 49=Kitchen, 50=Hot Food on the Move, 51=Hot Food on Move POD, 52=France - Full Line, 53=Per Una DC, 54=Outlets Only DC, 55=International Store, 56=NL - Full Line, 57=WH Smith, 58=Compass UK, 59=Relay France, 60=NS Stations, 61=Gift Card Partner, 62=BP Netherlands, 63=FSV Locations, 65=S.F.H Invest, 67=M&S Belgium, 68=Tourvest Inflight, 69=WH Smith High Street, 70=WHS Travel Stores, 71=Ocado Limited, 99=POS Retail Ref")
    private LocationEnums.LocationType locationType;

    @JsonProperty
    @Schema(description = "TACTICAL for foods - strategic should just be whether a store is stock maintained or not, and product hierarchy values should be in the product hierarchy")
    private List<StockMaintainIndicator> stockMaintainInd;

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
                .append(language, location.language)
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
                .append(hfssFlag, location.hfssFlag)
                .append(hfssDate, location.hfssDate)
                .append(operatorId, location.operatorId)
                .append(cHType, location.cHType)
                .append(foodType, location.foodType)
                .append(locationType, location.locationType)
				.append(stockMaintainInd, location.stockMaintainInd)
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
                .append(language)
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
                .append(hfssFlag)
                .append(hfssDate)
                .append(operatorId)
                .append(cHType)
                .append(foodType)
                .append(locationType)
				.append(stockMaintainInd)
                .toHashCode();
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
                .append("legacyShortDesc", legacyShortDesc)
                .append("facilities", facilities)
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

        @JsonProperty
        private String emailAddress;

        @JsonProperty
        private String emailType;

        public String getEmailAddress() {
            return emailAddress;
        }

        public void setEmailAddress(final String emailAddress) {
            this.emailAddress = emailAddress;
        }

        public String getEmailType() {
            return emailType;
        }

        public void setEmailType(final String emailType) {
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
