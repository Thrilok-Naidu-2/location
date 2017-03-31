package com.marksandspencer.location.domain;


import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder =
        {
        "partnerNo",
        "partnerFuncCode",
        "purchasingOrg",
        "partnerName",
        "partnerFuncDesc"
        })
public  class Partner {

    @XStreamAlias("PartnerNo")
    private String partnerNo;

    @XStreamAlias("PartnerFuncCode")
    private String partnerFuncCode;

    @XStreamAlias("PurchasingOrg")
    private String purchasingOrg;

    @XStreamAlias("PartnerName")
    private String partnerName;

    @XStreamAlias("PartnerFuncDesc")
    private String partnerFuncDesc;

    /**
     * Gets the value of the partnerNo property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getPartnerNo() {
        return partnerNo;
    }

    /**
     * Sets the value of the partnerNo property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setPartnerNo(final String value) {
        this.partnerNo = value;
    }

    /**
     * Gets the value of the partnerFuncCode property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getPartnerFuncCode() {
        return partnerFuncCode;
    }

    /**
     * Sets the value of the partnerFuncCode property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setPartnerFuncCode(final String value) {
        this.partnerFuncCode = value;
    }

    /**
     * Gets the value of the purchasingOrg property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getPurchasingOrg() {
        return purchasingOrg;
    }

    /**
     * Sets the value of the purchasingOrg property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setPurchasingOrg(final String value) {
        this.purchasingOrg = value;
    }

    /**
     * Gets the value of the partnerName property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getPartnerName() {
        return partnerName;
    }

    /**
     * Sets the value of the partnerName property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setPartnerName(final String value) {
        this.partnerName = value;
    }

    /**
     * Gets the value of the partnerFuncDesc property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getPartnerFuncDesc() {
        return partnerFuncDesc;
    }

    /**
     * Sets the value of the partnerFuncDesc property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setPartnerFuncDesc(final String value) {
        this.partnerFuncDesc = value;
    }

}



