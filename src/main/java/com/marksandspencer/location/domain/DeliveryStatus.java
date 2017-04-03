package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamAsAttribute;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
//@XmlType (name = "DeliveryStatus", propOrder =
//        {
//            "value"
//        })
@XmlType(name = "DeliveryStatus")
public  class DeliveryStatus {


    @XStreamAlias("Sun")
    @XStreamAsAttribute
    private String sun;

    @XStreamAlias("Mon")
    @XStreamAsAttribute
    private String mon;

    @XStreamAlias("Tue")
    @XStreamAsAttribute
    private String tue;

    @XStreamAlias("Wed")
    @XStreamAsAttribute
    private String wed;

    @XStreamAlias("Thu")
    @XStreamAsAttribute
    private String thu;

    @XStreamAlias("Fri")
    @XStreamAsAttribute
    private String fri;


    @XStreamAlias("Sat")
    @XStreamAsAttribute
    private String sat;




    /**
     * Gets the value of the sun property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSun() {
        return sun;
    }

    /**
     * Sets the value of the sun property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSun(final String value) {
        this.sun = value;
    }

    /**
     * Gets the value of the mon property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getMon() {
        return mon;
    }

    /**
     * Sets the value of the mon property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setMon(final String value) {
        this.mon = value;
    }

    /**
     * Gets the value of the tue property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getTue() {
        return tue;
    }

    /**
     * Sets the value of the tue property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setTue(final String value) {
        this.tue = value;
    }

    /**
     * Gets the value of the wed property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getWed() {
        return wed;
    }

    /**
     * Sets the value of the wed property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setWed(final String value) {
        this.wed = value;
    }

    /**
     * Gets the value of the thu property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getThu() {
        return thu;
    }

    /**
     * Sets the value of the thu property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setThu(final String value) {
        this.thu = value;
    }

    /**
     * Gets the value of the fri property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getFri() {
        return fri;
    }

    /**
     * Sets the value of the fri property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setFri(final String value) {
        this.fri = value;
    }

    /**
     * Gets the value of the sat property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSat() {
        return sat;
    }

    /**
     * Sets the value of the sat property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSat(final String value) {
        this.sat = value;
    }

}
