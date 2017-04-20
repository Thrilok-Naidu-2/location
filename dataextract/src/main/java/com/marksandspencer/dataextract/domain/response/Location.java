package com.marksandspencer.dataextract.domain.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;
import org.javers.core.metamodel.annotation.DiffIgnore;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlSchemaType;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder(
        {
        "locationId",
        "site",
        "storeTypeCode"
        })

@XmlAccessorType(XmlAccessType.FIELD)
@XmlRootElement(name = "location")
@Document(collection = "Location")
public class Location {

    @Id
    @JsonProperty
    @XStreamAlias("SiteNo")
    private String locationId;

    @JsonProperty
    @XStreamAlias("Site")
    private String site;


    @XStreamAlias("Calender")
    private String calender;


    @XStreamImplicit(itemFieldName = "ReceivePt")
    @DiffIgnore
    private List<String> receivePt;


    @XStreamImplicit(itemFieldName = "UnloadPt")
    @DiffIgnore
    private List<String> unloadPt;


    @XStreamImplicit(itemFieldName = "PaymentCardType")
    @DiffIgnore
    private List<String> paymentCardType;

    @DiffIgnore
    @XStreamImplicit(itemFieldName = "MerchantID")
    private List<String> merchantId;


    @XStreamAlias("AutoDASInd")
    private String autoDasInd;


    @XStreamAlias("SiteLatitude")
    private String siteLatitude;


    @XStreamAlias("SiteLongitude")
    private String siteLongitude;


    @XStreamAlias("Owner")
    private String owner;


    @XStreamAlias("IntlLocNo1")
    private String intlLocNo1;


    @XStreamAlias("IntLocNo2")
    private String intLocNo2;


    @XStreamAlias("IntLocNoInd")
    private String intLocNoInd;


    @XStreamAlias("CustOrderCollectionType")
    private String custOrderCollectionType;


    @XStreamAlias("ChannelCode")
    private String channelCode;



    @XmlSchemaType(name = "date")
    @XStreamAlias("ClosingDate")
    private LocalDate closingDate;


    @XmlSchemaType(name = "date")
    @XStreamAlias("OpeningDate")
    private LocalDate openingDate;


    @XStreamAlias("DivisionCode")
    private String divisionCode;


    @XStreamAlias("DivisionID")
    private String divisionId;


    @XStreamAlias("AreaID")
    private String areaId;



    @XStreamAlias("MainCtrySite")
    private String mainCtrySite;

    @DiffIgnore
    @XStreamAlias("DeliveryStatus")
    private DeliveryStatus deliveryStatus;


    @XStreamAlias("SingleDeliveryInd")
    private String singleDeliveryInd;


    @JsonProperty
    @XStreamAlias("StoreTypeCode")
    private String storeTypeCode;


    @XStreamAlias("StoreReportSeqNo")
    private String storeReportSeqNo;


    @XStreamAlias("CFTOInd")
    private String cftoInd;


    @XStreamAlias("LocationTypeName")
    private String locationTypeName;


    @XStreamAlias("VatRegionNo")
    private String vatRegionNo;


    @XStreamAlias("DivisionDesc")
    private String divisionDesc;


    @XStreamAlias("AreaDesc")
    private String areaDesc;


    @XStreamAlias("StoreClass")
    private String storeClass;


    @XStreamAlias("SiteProfile")
    private String siteProfile;


    @XStreamAlias("ExportInterInd")
    private String exportInterInd;


    @XStreamAlias("SiteCat")
    private String siteCat;


    @XStreamAlias("LocationType")
    private String locationType;


    @XStreamAlias("SalesOrg")
    private String salesOrg;


    @XStreamAlias("DistrChannel")
    private String distrChannel;


    @XStreamAlias("AccountGrp")
    private String accountGrp;


    public void setReceivePt(final List<String> receivePt) {
        this.receivePt = receivePt;
    }

    public void setUnloadPt(final List<String> unloadPt) {
        this.unloadPt = unloadPt;
    }

    public void setPaymentCardType(final List<String> paymentCardType) {
        this.paymentCardType = paymentCardType;
    }

    public void setMerchantId(final List<String> merchantId) {
        this.merchantId = merchantId;
    }

    public void setArticleGroup(final List<ArticleGroup> articleGroup) {
        this.articleGroup = articleGroup;
    }

    public void setOrganisation(final List<Organisation> organisation) {
        this.organisation = organisation;
    }

    public void setDistributionChannel(final List<DistributionChannel> distributionChannel) {
        this.distributionChannel = distributionChannel;
    }

    public void setTradingHoursException(final List<TradingHoursException> tradingHoursException) {
        this.tradingHoursException = tradingHoursException;
    }

    public void setDeliveryStatusException(final List<DeliveryStatusException> deliveryStatusException) {
        this.deliveryStatusException = deliveryStatusException;
    }


    public void setCustomer(final List<Customer> customer) {
        this.customer = customer;
    }

    public void setSupplySite(final List<SupplySite> supplySite) {
        this.supplySite = supplySite;
    }

    @XStreamAlias("CustomerNumber")
    private String customerNumber;

    @DiffIgnore
    @XStreamImplicit(itemFieldName = "ArticleGroup")
    private List<ArticleGroup> articleGroup;

    @DiffIgnore
    @XStreamImplicit(itemFieldName = "Organisation")
    private List<Organisation> organisation;

    @DiffIgnore
    @XStreamImplicit(itemFieldName = "DistributionChannel")
    private List<DistributionChannel> distributionChannel;


    @DiffIgnore
    @XStreamAlias("GoodsReceipt")
    private GoodsReceipt goodsReceipt;

    @DiffIgnore
    @XStreamImplicit(itemFieldName = "TradingHoursException")
    private List<TradingHoursException> tradingHoursException;


    @DiffIgnore
    @XStreamImplicit(itemFieldName = "DeliveryStatusException")
    private List<DeliveryStatusException> deliveryStatusException;

    @DiffIgnore
    @XStreamAlias("Listing")
    private Listing listing;


    @DiffIgnore
    @XStreamAlias("Purchasing")
    private Purchasing purchasing;

    @DiffIgnore
    @XStreamAlias("POS")
    private Pos pos;

    @DiffIgnore
    @XStreamAlias("Layout")
    private Layout layout;

    @DiffIgnore
    @XStreamImplicit(itemFieldName = "Customer")
    private List<Customer> customer;

    @DiffIgnore
    @XStreamImplicit(itemFieldName = "SupplySite")
    private List<SupplySite> supplySite;

    /**
     * Gets the value of the locationId property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getLocationId() {
        return locationId;
    }

    /**
     * Sets the value of the locationId property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setLocationId(final String value) {
        this.locationId = value;
    }

    /**
     * Gets the value of the site property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSite() {
        return site;
    }

    /**
     * Sets the value of the site property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSite(final String value) {
        this.site = value;
    }

    /**
     * Gets the value of the calender property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getCalender() {
        return calender;
    }

    /**
     * Sets the value of the calender property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setCalender(final String value) {
        this.calender = value;
    }

    /**
     * Gets the value of the receivePt property.
     *
     *
     *<p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the receivePt property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getReceivePt().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link String }
     *
     *
     */
    public List<String> getReceivePt() {
        if (receivePt == null) {
            receivePt = new ArrayList<String>();
        }
        return this.receivePt;
    }

    /**
     * Gets the value of the unloadPt property.
     *
     *
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the unloadPt property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getUnloadPt().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link String }
     *
     *
     */
    public List<String> getUnloadPt() {
        if (unloadPt == null) {
            unloadPt = new ArrayList<String>();
        }
        return this.unloadPt;
    }

    /**
     * Gets the value of the paymentCardType property.
     *
     *
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the paymentCardType property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getPaymentCardType().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link String }
     *
     *
     */
    public List<String> getPaymentCardType() {
        if (paymentCardType == null) {
            paymentCardType = new ArrayList<String>();
        }
        return this.paymentCardType;
    }

    /**
     * Gets the value of the merchantId property.
     *
     *
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the merchantId property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getMerchantId().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link String }
     *
     *
     */
    public List<String> getMerchantId() {
        if (merchantId == null) {
            merchantId = new ArrayList<String>();
        }
        return this.merchantId;
    }

    /**
     * Gets the value of the autoDasInd property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAutoDasInd() {
        return autoDasInd;
    }

    /**
     * Sets the value of the autoDasInd property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAutoDasInd(final String value) {
        this.autoDasInd = value;
    }

    /**
     * Gets the value of the siteLatitude property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSiteLatitude() {
        return siteLatitude;
    }

    /**
     * Sets the value of the siteLatitude property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSiteLatitude(final String value) {
        this.siteLatitude = value;
    }

    /**
     * Gets the value of the siteLongitude property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSiteLongitude() {
        return siteLongitude;
    }

    /**
     * Sets the value of the siteLongitude property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSiteLongitude(final String value) {
        this.siteLongitude = value;
    }

    /**
     * Gets the value of the owner property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getOwner() {
        return owner;
    }

    /**
     * Sets the value of the owner property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setOwner(final String value) {
        this.owner = value;
    }

    /**
     * Gets the value of the intlLocNo1 property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getIntlLocNo1() {
        return intlLocNo1;
    }

    /**
     * Sets the value of the intlLocNo1 property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setIntlLocNo1(final String value) {
        this.intlLocNo1 = value;
    }

    /**
     * Gets the value of the intLocNo2 property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getIntLocNo2() {
        return intLocNo2;
    }

    /**
     * Sets the value of the intLocNo2 property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setIntLocNo2(final String value) {
        this.intLocNo2 = value;
    }

    /**
     * Gets the value of the intLocNoInd property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getIntLocNoInd() {
        return intLocNoInd;
    }

    /**
     * Sets the value of the intLocNoInd property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setIntLocNoInd(final String value) {
        this.intLocNoInd = value;
    }

    /**
     * Gets the value of the custOrderCollectionType property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getCustOrderCollectionType() {
        return custOrderCollectionType;
    }

    /**
     * Sets the value of the custOrderCollectionType property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setCustOrderCollectionType(final String value) {
        this.custOrderCollectionType = value;
    }

    /**
     * Gets the value of the channelCode property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getChannelCode() {
        return channelCode;
    }

    /**
     * Sets the value of the channelCode property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setChannelCode(final String value) {
        this.channelCode = value;
    }

    /**
     * Gets the value of the closingDate property.
     *
     * @return
     *     possible object is
     *     {@link Date }
     *
     */
    public LocalDate getClosingDate() {
        return closingDate;
    }

    /**
     * Sets the value of the closingDate property.
     *
     * @param value
     *     allowed object is
     *     {@link Date }
     *
     */
    public void setClosingDate(final LocalDate value) {
        this.closingDate = value;
    }

    /**
     * Gets the value of the openingDate property.
     *
     * @return
     *     possible object is
     *     {@link Date }
     *
     */
    public LocalDate getOpeningDate() {
        return openingDate;
    }

    /**
     * Sets the value of the openingDate property.
     *
     * @param value
     *     allowed object is
     *     {@link Date }
     *
     */
    public void setOpeningDate(final LocalDate value) {
        this.openingDate = value;
    }

    /**
     * Gets the value of the divisionCode property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getDivisionCode() {
        return divisionCode;
    }

    /**
     * Sets the value of the divisionCode property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setDivisionCode(final String value) {
        this.divisionCode = value;
    }

    /**
     * Gets the value of the divisionId property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getDivisionId() {
        return divisionId;
    }

    /**
     * Sets the value of the divisionId property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setDivisionId(final String value) {
        this.divisionId = value;
    }

    /**
     * Gets the value of the areaId property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAreaId() {
        return areaId;
    }

    /**
     * Sets the value of the areaId property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAreaId(final String value) {
        this.areaId = value;
    }

    /**
     * Gets the value of the mainCtrySite property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getMainCtrySite() {
        return mainCtrySite;
    }

    /**
     * Sets the value of the mainCtrySite property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setMainCtrySite(final String value) {
        this.mainCtrySite = value;
    }

    /**
     * Gets the value of the deliveryStatus property.
     *
     * @return
     *     possible object is
     *     {@link DeliveryStatus }
     *
     */
    public DeliveryStatus getDeliveryStatus() {
        return deliveryStatus;
    }

    /**
     * Sets the value of the deliveryStatus property.
     *
     * @param value
     *     allowed object is
     *     {@link DeliveryStatus }
     *
     */
    public void setDeliveryStatus(final DeliveryStatus value) {
        this.deliveryStatus = value;
    }

    /**
     * Gets the value of the singleDeliveryInd property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSingleDeliveryInd() {
        return singleDeliveryInd;
    }

    /**
     * Sets the value of the singleDeliveryInd property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSingleDeliveryInd(final String value) {
        this.singleDeliveryInd = value;
    }

    /**
     * Gets the value of the storeTypeCode property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getStoreTypeCode() {
        return storeTypeCode;
    }

    /**
     * Sets the value of the storeTypeCode property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setStoreTypeCode(final String value) {
        this.storeTypeCode = value;
    }

    /**
     * Gets the value of the storeReportSeqNo property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getStoreReportSeqNo() {
        return storeReportSeqNo;
    }

    /**
     * Sets the value of the storeReportSeqNo property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setStoreReportSeqNo(final String value) {
        this.storeReportSeqNo = value;
    }

    /**
     * Gets the value of the cftoInd property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getCftoInd() {
        return cftoInd;
    }

    /**
     * Sets the value of the cftoInd property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setCftoInd(final String value) {
        this.cftoInd = value;
    }

    /**
     * Gets the value of the locationTypeName property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getLocationTypeName() {
        return locationTypeName;
    }

    /**
     * Sets the value of the locationTypeName property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setLocationTypeName(final String value) {
        this.locationTypeName = value;
    }

    /**
     * Gets the value of the vatRegionNo property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getVatRegionNo() {
        return vatRegionNo;
    }

    /**
     * Sets the value of the vatRegionNo property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setVatRegionNo(final String value) {
        this.vatRegionNo = value;
    }

    /**
     * Gets the value of the divisionDesc property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getDivisionDesc() {
        return divisionDesc;
    }

    /**
     * Sets the value of the divisionDesc property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setDivisionDesc(final String value) {
        this.divisionDesc = value;
    }

    /**
     * Gets the value of the areaDesc property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAreaDesc() {
        return areaDesc;
    }

    /**
     * Sets the value of the areaDesc property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAreaDesc(final String value) {
        this.areaDesc = value;
    }

    /**
     * Gets the value of the storeClass property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getStoreClass() {
        return storeClass;
    }

    /**
     * Sets the value of the storeClass property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setStoreClass(final String value) {
        this.storeClass = value;
    }

    /**
     * Gets the value of the siteProfile property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSiteProfile() {
        return siteProfile;
    }

    /**
     * Sets the value of the siteProfile property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSiteProfile(final String value) {
        this.siteProfile = value;
    }

    /**
     * Gets the value of the exportInterInd property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getExportInterInd() {
        return exportInterInd;
    }

    /**
     * Sets the value of the exportInterInd property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setExportInterInd(final String value) {
        this.exportInterInd = value;
    }

    /**
     * Gets the value of the siteCat property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSiteCat() {
        return siteCat;
    }

    /**
     * Sets the value of the siteCat property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSiteCat(final String value) {
        this.siteCat = value;
    }

    /**
     * Gets the value of the locationType property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getLocationType() {
        return locationType;
    }

    /**
     * Sets the value of the locationType property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setLocationType(final String value) {
        this.locationType = value;
    }

    /**
     * Gets the value of the salesOrg property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSalesOrg() {
        return salesOrg;
    }

    /**
     * Sets the value of the salesOrg property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSalesOrg(final String value) {
        this.salesOrg = value;
    }

    /**
     * Gets the value of the distrChannel property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getDistrChannel() {
        return distrChannel;
    }

    /**
     * Sets the value of the distrChannel property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setDistrChannel(final String value) {
        this.distrChannel = value;
    }

    /**
     * Gets the value of the accountGrp property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAccountGrp() {
        return accountGrp;
    }

    /**
     * Sets the value of the accountGrp property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAccountGrp(final String value) {
        this.accountGrp = value;
    }

    /**
     * Gets the value of the customerNumber property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getCustomerNumber() {
        return customerNumber;
    }

    /**
     * Sets the value of the customerNumber property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setCustomerNumber(final String value) {
        this.customerNumber = value;
    }

    /**
     * Gets the value of the articleGroup property.
     *
     *
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the articleGroup property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getArticleGroup().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link ArticleGroup }
     *
     *
     */
    public List<ArticleGroup> getArticleGroup() {
        if (articleGroup == null) {
            articleGroup = new ArrayList<ArticleGroup>();
        }
        return this.articleGroup;
    }

    /**
     * Gets the value of the organisation property.
     *
     *
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the organisation property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getOrganisation().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link Organisation }
     *
     *
     */
    public List<Organisation> getOrganisation() {
        if (organisation == null) {
            organisation = new ArrayList<Organisation>();
        }
        return this.organisation;
    }

    /**
     * Gets the value of the distributionChannel property.
     *
     *
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the distributionChannel property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getDistributionChannel().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link DistributionChannel }
     *
     *
     */
    public List<DistributionChannel> getDistributionChannel() {
        if (distributionChannel == null) {
            distributionChannel = new ArrayList<DistributionChannel>();
        }
        return this.distributionChannel;
    }

    /**
     * Gets the value of the goodsReceipt property.
     *
     * @return
     *     possible object is
     *     {@link GoodsReceipt }
     *
     */
    public GoodsReceipt getGoodsReceipt() {
        return goodsReceipt;
    }

    /**
     * Sets the value of the goodsReceipt property.
     *
     * @param value
     *     allowed object is
     *     {@link GoodsReceipt }
     *
     */
    public void setGoodsReceipt(final GoodsReceipt value) {
        this.goodsReceipt = value;
    }

    /**
     * Gets the value of the tradingHoursException property.
     *
     *
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the tradingHoursException property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getTradingHoursException().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link TradingHoursException }
     *
     *
     */
    public List<TradingHoursException> getTradingHoursException() {
        if (tradingHoursException == null) {
            tradingHoursException = new ArrayList<TradingHoursException>();
        }
        return this.tradingHoursException;
    }

    /**
     * Gets the value of the deliveryStatusException property.
     *
     *
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the deliveryStatusException property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getDeliveryStatusException().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link DeliveryStatusException }
     *
     *
     */
    public List<DeliveryStatusException> getDeliveryStatusException() {
        if (deliveryStatusException == null) {
            deliveryStatusException = new ArrayList<DeliveryStatusException>();
        }
        return this.deliveryStatusException;
    }

    /**
     * Gets the value of the listing property.
     *
     * @return
     *     possible object is
     *     {@link Listing }
     *
     */
    public Listing getListing() {
        return listing;
    }

    /**
     * Sets the value of the listing property.
     *
     * @param value
     *     allowed object is
     *     {@link Listing }
     *
     */
    public void setListing(final Listing value) {
        this.listing = value;
    }

    /**
     * Gets the value of the purchasing property.
     *
     * @return
     *     possible object is
     *     {@link Purchasing }
     *
     */
    public Purchasing getPurchasing() {
        return purchasing;
    }

    /**
     * Sets the value of the purchasing property.
     *
     * @param value
     *     allowed object is
     *     {@link Purchasing }
     *
     */
    public void setPurchasing(final Purchasing value) {
        this.purchasing = value;
    }

    /**
     * Gets the value of the pos property.
     *
     * @return
     *     possible object is
     *     {@link Pos }
     *
     */
    public Pos getPos() {
        return pos;
    }

    /**
     * Sets the value of the pos property.
     *
     * @param value
     *     allowed object is
     *     {@link Pos }
     *
     */
    public void setPos(final Pos value) {
        this.pos = value;
    }

    /**
     * Gets the value of the layout property.
     *
     * @return
     *     possible object is
     *     {@link Layout }
     *
     */
    public Layout getLayout() {
        return layout;
    }

    /**
     * Sets the value of the layout property.
     *
     * @param value
     *     allowed object is
     *     {@link Layout }
     *
     */
    public void setLayout(final Layout value) {
        this.layout = value;
    }

    /**
     * Gets the value of the customer property.
     *
     *
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the customer property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getCustomer().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link Customer }
     *
     *
     */
    public List<Customer> getCustomer() {
        if (customer == null) {
            customer = new ArrayList<Customer>();
        }
        return this.customer;
    }

    /**
     * Gets the value of the supplySite property.
     *
     *
     * <p>This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the supplySite property.
     *
     *
     * <p>For example, to add a new item, do as follows:
     * <pre>
     *    getSupplySite().add(newItem);
     * </pre>
     *
     *
     *
     * <p>Objects of the following type(s) are allowed in the list
     * {@link SupplySite }
     *
     *
     */
    public List<SupplySite> getSupplySite() {
        if (supplySite == null) {
            supplySite = new ArrayList<SupplySite>();
        }
        return this.supplySite;
    }
}
