package com.marksandspencer.location.domain;

import javax.xml.bind.annotation.*;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name="DeliveryStatus",propOrder = {
    "value"
})
public  class DeliveryStatus {

    //TODO
    @XmlValue
    private String value;
    @XmlAttribute(name = "Sun")
    private String sun;
    @XmlAttribute(name = "Mon")
    private String mon;
    @XmlAttribute(name = "Tue")
    private String tue;
    @XmlAttribute(name = "Wed")
    private String wed;
    @XmlAttribute(name = "Thu")
    private String thu;
    @XmlAttribute(name = "Fri")
    private String fri;
    @XmlAttribute(name = "Sat")
    private String sat;

    /**
     * Gets the value of the value property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getValue() {
        return value;
    }

    /**
     * Sets the value of the value property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setValue(String value) {
        this.value = value;
    }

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
    public void setSun(String value) {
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
    public void setMon(String value) {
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
    public void setTue(String value) {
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
    public void setWed(String value) {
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
    public void setThu(String value) {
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
    public void setFri(String value) {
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
    public void setSat(String value) {
        this.sat = value;
    }

}
