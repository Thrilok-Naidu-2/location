package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {
        "autoPO",
        "roiInd",
        "incrementTime"
})
public  class Purchasing {

    @XStreamAlias("AutoPO")
    private String autoPO;
    @XStreamAlias("ROIInd")
    private String roiInd;
    @XStreamAlias("IncrementTime")
    private String incrementTime;

    /**
     * Gets the value of the autoPO property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAutoPO() {
        return autoPO;
    }

    /**
     * Sets the value of the autoPO property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAutoPO(String value) {
        this.autoPO = value;
    }

    /**
     * Gets the value of the roiInd property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getROIInd() {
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
    public void setROIInd(String value) {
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
    public void setIncrementTime(String value) {
        this.incrementTime = value;
    }

}
