package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import java.time.LocalDate;
import java.util.Date;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Layout", propOrder =
        {
        "layout",
        "areaSchema",
        "salesArea",
        "salesAreaUnit",
        "spaceMgmtProfile",
        "blockingReason",
        "blockFromDate",
        "blockToDate"
        })
public  class Layout {

    @XStreamAlias("Layout")
    private String layout;

    @XStreamAlias("AreaSchema")
    private String areaSchema;

    @XStreamAlias("SalesArea")
    private String salesArea;

    @XStreamAlias("SalesAreaUnit")
    private String salesAreaUnit;

    @XStreamAlias("SpaceMgmtProfile")
    private String spaceMgmtProfile;

    @XStreamAlias("BlockingReason")
    private String blockingReason;

    @XStreamAlias("BlockFromDate")
    @XmlSchemaType(name = "date")
    private LocalDate blockFromDate;

    @XStreamAlias("BlockToDate")
    @XmlSchemaType(name = "date")
    private LocalDate blockToDate;

    /**
     * Gets the value of the layout property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getLayout() {
        return layout;
    }

    /**
     * Sets the value of the layout property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setLayout(final String value) {
        this.layout = value;
    }

    /**
     * Gets the value of the areaSchema property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAreaSchema() {
        return areaSchema;
    }

    /**
     * Sets the value of the areaSchema property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAreaSchema(final String value) {
        this.areaSchema = value;
    }

    /**
     * Gets the value of the salesArea property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSalesArea() {
        return salesArea;
    }

    /**
     * Sets the value of the salesArea property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSalesArea(final String value) {
        this.salesArea = value;
    }

    /**
     * Gets the value of the salesAreaUnit property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSalesAreaUnit() {
        return salesAreaUnit;
    }

    /**
     * Sets the value of the salesAreaUnit property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSalesAreaUnit(final String value) {
        this.salesAreaUnit = value;
    }

    /**
     * Gets the value of the spaceMgmtProfile property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSpaceMgmtProfile() {
        return spaceMgmtProfile;
    }

    /**
     * Sets the value of the spaceMgmtProfile property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSpaceMgmtProfile(final String value) {
        this.spaceMgmtProfile = value;
    }

    /**
     * Gets the value of the blockingReason property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getBlockingReason() {
        return blockingReason;
    }

    /**
     * Sets the value of the blockingReason property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setBlockingReason(final String value) {
        this.blockingReason = value;
    }

    /**
     * Gets the value of the blockFromDate property.
     *
     * @return
     *     possible object is
     *     {@link Date }
     *
     */
    public LocalDate getBlockFromDate() {
        return blockFromDate;
    }

    /**
     * Sets the value of the blockFromDate property.
     *
     * @param value
     *     allowed object is
     *     {@link Date }
     *
     */
    public void setBlockFromDate(final LocalDate value) {
        this.blockFromDate = value;
    }

    /**
     * Gets the value of the blockToDate property.
     *
     * @return
     *     possible object is
     *     {@link Date }
     *
     */
    public LocalDate getBlockToDate() {
        return blockToDate;
    }

    /**
     * Sets the value of the blockToDate property.
     *
     * @param value
     *     allowed object is
     *     {@link Date }
     *
     */
    public void setBlockToDate(final LocalDate value) {
        this.blockToDate = value;
    }

}
