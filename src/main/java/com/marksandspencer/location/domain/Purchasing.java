package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder =
        {
        "autoPo",
        "roiInd",
        "incrementTime"
        })
public  class Purchasing {

    @XStreamAlias("AutoPO")
    private String autoPo;

    @XStreamAlias("ROIInd")
    private String roiInd;

    @XStreamAlias("IncrementTime")
    private String incrementTime;

    /**
     * Gets the value of the autoPo property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAutoPo() {
        return autoPo;
    }

    /**
     * Sets the value of the autoPo property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAutoPo(final String value) {
        this.autoPo = value;
    }

    /**
     * Gets the value of the roiInd property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getRoiInd() {
        return roiInd;
    }

    /**
     * Sets the value of the roiInd property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setRoiInd(final String value) {
        this.roiInd = value;
    }

    /**
     * Gets the value of the incrementTime property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getIncrementTime() {
        return incrementTime;
    }

    /**
     * Sets the value of the incrementTime property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setIncrementTime(final String value) {
        this.incrementTime = value;
    }

}
