package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder =
        {
        "salesOrg",
        "distrChannel",
        "division",
        "salesDistrict",
        "salesOffice",
        "salesAreaDetermination",
        "currency",
        "orderBlock",
        "deleteFlag"
        })
public  class Organisation {

    @XStreamAlias("SalesOrg")
    private String salesOrg;

    @XStreamAlias("DistrChannel")
    private String distrChannel;

    @XStreamAlias("Division")
    private String division;

    @XStreamAlias("SalesDistrict")
    private String salesDistrict;

    @XStreamAlias("SalesOffice")
    private String salesOffice;

    @XStreamAlias("SalesAreaDetermination")
    private String salesAreaDetermination;

    @XStreamAlias("Currency")
    private String currency;

    @XStreamAlias("OrderBlock")
    private String orderBlock;

    @XStreamAlias("DeleteFlag")
    private String deleteFlag;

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
     * Gets the value of the division property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getDivision() {
        return division;
    }

    /**
     * Sets the value of the division property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setDivision(final String value) {
        this.division = value;
    }

    /**
     * Gets the value of the salesDistrict property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSalesDistrict() {
        return salesDistrict;
    }

    /**
     * Sets the value of the salesDistrict property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSalesDistrict(final String value) {
        this.salesDistrict = value;
    }

    /**
     * Gets the value of the salesOffice property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSalesOffice() {
        return salesOffice;
    }

    /**
     * Sets the value of the salesOffice property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSalesOffice(final String value) {
        this.salesOffice = value;
    }

    /**
     * Gets the value of the salesAreaDetermination property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSalesAreaDetermination() {
        return salesAreaDetermination;
    }

    /**
     * Sets the value of the salesAreaDetermination property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSalesAreaDetermination(final String value) {
        this.salesAreaDetermination = value;
    }

    /**
     * Gets the value of the currency property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getCurrency() {
        return currency;
    }

    /**
     * Sets the value of the currency property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setCurrency(final String value) {
        this.currency = value;
    }

    /**
     * Gets the value of the orderBlock property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getOrderBlock() {
        return orderBlock;
    }

    /**
     * Sets the value of the orderBlock property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setOrderBlock(final String value) {
        this.orderBlock = value;
    }

    /**
     * Gets the value of the deleteFlag property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getDeleteFlag() {
        return deleteFlag;
    }

    /**
     * Sets the value of the deleteFlag property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setDeleteFlag(final String value) {
        this.deleteFlag = value;
    }

}
