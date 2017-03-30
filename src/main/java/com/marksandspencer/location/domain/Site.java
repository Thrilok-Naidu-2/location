package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.util.ArrayList;
import java.util.List;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import javax.xml.datatype.XMLGregorianCalendar;



@XmlAccessorType//(XmlAccessType.FIELD)
@XmlType(propOrder = {
        "siteNo",
        "site",
        "calender",
        "receivePt",
        "unloadPt",
        "paymentCardType",
        "merchantID",
        "autoDASInd",
        "siteLatitude",
        "siteLongitude",
        "owner",
        "intlLocNo1",
        "intLocNo2",
        "intLocNoInd",
        "custOrderCollectionType",
        "channelCode",
        "closingDate",
        "openingDate",
        "divisionCode",
        "divisionID",
        "areaID",
        "mainCtrySite",
        "deliveryStatus",
        "singleDeliveryInd",
        "storeTypeCode",
        "storeReportSeqNo",
        "cftoInd",
        "locationTypeName",
        "vatRegionNo",
        "divisionDesc",
        "areaDesc",
        "storeClass",
        "siteProfile",
        "exportInterInd",
        "siteCat",
        "locationType",
        "salesOrg",
        "distrChannel",
        "accountGrp",
        "customerNumber",
        "articleGroup",
        "organisation",
        "distributionChannel",
        "goodsReceipt",
        "tradingHoursException",
        "deliveryStatusException",
        "listing",
        "purchasing",
        "pos",
        "layout",
        "customer",
        "supplySite"
})
@XmlRootElement(name = "Site")
@XStreamAlias("Site")
public class Site {

    @XStreamAlias("SiteNo")
    private String siteNo;


    @XStreamAlias("Site")
    private String site;


    @XStreamAlias("Calender")
    private String calender;


    @XStreamAlias("ReceivePt")
    private List<String> receivePt;


    @XStreamAlias("UnloadPt")
    private List<String> unloadPt;


    @XStreamAlias("PaymentCardType")
    private List<String> paymentCardType;


    @XStreamAlias("MerchantID")
    private List<String> merchantID;


    @XStreamAlias("AutoDASInd")
    private String autoDASInd;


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
    private XMLGregorianCalendar closingDate;


    @XmlSchemaType(name = "date")
    @XStreamAlias("OpeningDate")
    private XMLGregorianCalendar openingDate;


    @XStreamAlias("DivisionCode")
    private String divisionCode;


    @XStreamAlias("DivisionID")
    private String divisionID;


    @XStreamAlias("AreaID")
    private String areaID;



    @XStreamAlias("MainCtrySite")
    private String mainCtrySite;


    @XStreamAlias("DeliveryStatus")
    private DeliveryStatus deliveryStatus;


    @XStreamAlias("SingleDeliveryInd")
    private String singleDeliveryInd;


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


    public void setReceivePt(List<String> receivePt) {
        this.receivePt = receivePt;
    }

    public void setUnloadPt(List<String> unloadPt) {
        this.unloadPt = unloadPt;
    }

    public void setPaymentCardType(List<String> paymentCardType) {
        this.paymentCardType = paymentCardType;
    }

    public void setMerchantID(List<String> merchantID) {
        this.merchantID = merchantID;
    }

    public String getCftoInd() {
        return cftoInd;
    }

    public void setCftoInd(String cftoInd) {
        this.cftoInd = cftoInd;
    }

    public void setArticleGroup(List<ArticleGroup> articleGroup) {
        this.articleGroup = articleGroup;
    }

    public void setOrganisation(List<Organisation> organisation) {
        this.organisation = organisation;
    }

    public void setDistributionChannel(List<DistributionChannel> distributionChannel) {
        this.distributionChannel = distributionChannel;
    }

    public void setTradingHoursException(List<TradingHoursException> tradingHoursException) {
        this.tradingHoursException = tradingHoursException;
    }

    public void setDeliveryStatusException(List<DeliveryStatusException> deliveryStatusException) {
        this.deliveryStatusException = deliveryStatusException;
    }

    public POS getPos() {
        return pos;
    }

    public void setPos(POS pos) {
        this.pos = pos;
    }

    public void setCustomer(List<Customer> customer) {
        this.customer = customer;
    }

    public void setSupplySite(List<SupplySite> supplySite) {
        this.supplySite = supplySite;
    }

    @XStreamAlias("CustomerNumber")

    private String customerNumber;
    @XStreamImplicit(itemFieldName="ArticleGroup")
    private List<ArticleGroup> articleGroup;
    @XStreamImplicit(itemFieldName="Organisation")
    private List<Organisation> organisation;
    @XStreamImplicit(itemFieldName="DistributionChannel")
    private List<DistributionChannel> distributionChannel;
    @XStreamAlias("GoodsReceipt")
    private GoodsReceipt goodsReceipt;
    @XStreamImplicit(itemFieldName="TradingHoursException")
    private List<TradingHoursException> tradingHoursException;
    @XStreamImplicit(itemFieldName="DeliveryStatusException")
    private List<DeliveryStatusException> deliveryStatusException;
    @XStreamAlias("Listing")
    private Listing listing;
    @XStreamAlias("Purchasing")
    private Purchasing purchasing;
    @XStreamAlias("POS")
    private POS pos;
    @XStreamAlias("Layout")
    private Layout layout;
    @XStreamImplicit(itemFieldName="Customer")
    private List<Customer> customer;
    @XStreamImplicit(itemFieldName="SupplySite")
    private List<SupplySite> supplySite;

    /**
     * Gets the value of the siteNo property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSiteNo() {
        return siteNo;
    }

    /**
     * Sets the value of the siteNo property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSiteNo(String value) {
        this.siteNo = value;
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
    public void setSite(String value) {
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
    public void setCalender(String value) {
        this.calender = value;
    }

    /**
     * Gets the value of the receivePt property.
     *
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the receivePt property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getReceivePt().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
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
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the unloadPt property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getUnloadPt().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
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
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the paymentCardType property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getPaymentCardType().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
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
     * Gets the value of the merchantID property.
     *
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the merchantID property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getMerchantID().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
     * {@link String }
     *
     *
     */
    public List<String> getMerchantID() {
        if (merchantID == null) {
            merchantID = new ArrayList<String>();
        }
        return this.merchantID;
    }

    /**
     * Gets the value of the autoDASInd property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAutoDASInd() {
        return autoDASInd;
    }

    /**
     * Sets the value of the autoDASInd property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAutoDASInd(String value) {
        this.autoDASInd = value;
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
    public void setSiteLatitude(String value) {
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
    public void setSiteLongitude(String value) {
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
    public void setOwner(String value) {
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
    public void setIntlLocNo1(String value) {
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
    public void setIntLocNo2(String value) {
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
    public void setIntLocNoInd(String value) {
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
    public void setCustOrderCollectionType(String value) {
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
    public void setChannelCode(String value) {
        this.channelCode = value;
    }

    /**
     * Gets the value of the closingDate property.
     *
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *
     */
    public XMLGregorianCalendar getClosingDate() {
        return closingDate;
    }

    /**
     * Sets the value of the closingDate property.
     *
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *
     */
    public void setClosingDate(XMLGregorianCalendar value) {
        this.closingDate = value;
    }

    /**
     * Gets the value of the openingDate property.
     *
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *
     */
    public XMLGregorianCalendar getOpeningDate() {
        return openingDate;
    }

    /**
     * Sets the value of the openingDate property.
     *
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *
     */
    public void setOpeningDate(XMLGregorianCalendar value) {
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
    public void setDivisionCode(String value) {
        this.divisionCode = value;
    }

    /**
     * Gets the value of the divisionID property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getDivisionID() {
        return divisionID;
    }

    /**
     * Sets the value of the divisionID property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setDivisionID(String value) {
        this.divisionID = value;
    }

    /**
     * Gets the value of the areaID property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAreaID() {
        return areaID;
    }

    /**
     * Sets the value of the areaID property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAreaID(String value) {
        this.areaID = value;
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
    public void setMainCtrySite(String value) {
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
    public void setDeliveryStatus(DeliveryStatus value) {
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
    public void setSingleDeliveryInd(String value) {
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
    public void setStoreTypeCode(String value) {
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
    public void setStoreReportSeqNo(String value) {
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
    public String getCFTOInd() {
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
    public void setCFTOInd(String value) {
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
    public void setLocationTypeName(String value) {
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
    public void setVatRegionNo(String value) {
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
    public void setDivisionDesc(String value) {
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
    public void setAreaDesc(String value) {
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
    public void setStoreClass(String value) {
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
    public void setSiteProfile(String value) {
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
    public void setExportInterInd(String value) {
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
    public void setSiteCat(String value) {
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
    public void setLocationType(String value) {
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
    public void setSalesOrg(String value) {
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
    public void setDistrChannel(String value) {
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
    public void setAccountGrp(String value) {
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
    public void setCustomerNumber(String value) {
        this.customerNumber = value;
    }

    /**
     * Gets the value of the articleGroup property.
     *
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the articleGroup property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getArticleGroup().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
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
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the organisation property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getOrganisation().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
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
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the distributionChannel property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getDistributionChannel().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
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
    public void setGoodsReceipt(GoodsReceipt value) {
        this.goodsReceipt = value;
    }

    /**
     * Gets the value of the tradingHoursException property.
     *
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the tradingHoursException property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getTradingHoursException().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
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
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the deliveryStatusException property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getDeliveryStatusException().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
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
    public void setListing(Listing value) {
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
    public void setPurchasing(Purchasing value) {
        this.purchasing = value;
    }

    /**
     * Gets the value of the pos property.
     *
     * @return
     *     possible object is
     *     {@link POS }
     *
     */
    public POS getPOS() {
        return pos;
    }

    /**
     * Sets the value of the pos property.
     *
     * @param value
     *     allowed object is
     *     {@link POS }
     *
     */
    public void setPOS(POS value) {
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
    public void setLayout(Layout value) {
        this.layout = value;
    }

    /**
     * Gets the value of the customer property.
     *
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the customer property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getCustomer().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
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
     * <p>
     * This accessor method returns a reference to the live list,
     * not a snapshot. Therefore any modification you make to the
     * returned list will be present inside the JAXB object.
     * This is why there is not a <CODE>set</CODE> method for the supplySite property.
     *
     * <p>
     * For example, to add a new item, do as follows:
     * <pre>
     *    getSupplySite().add(newItem);
     * </pre>
     *
     *
     * <p>
     * Objects of the following type(s) are allowed in the list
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
