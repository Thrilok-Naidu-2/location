package com.marksandspencer.location.domain;

import javax.xml.bind.annotation.*;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {
        "value"
})
public class DayOfWeek{
    //TODO
    @XmlValue
    private String value;
    @XmlAttribute(name = "Morning")
    private String morning;
    @XmlAttribute(name = "MorningFrom")
    private String morningFrom;
    @XmlAttribute(name = "AfternoonFrom")
    private String afternoonFrom;
    @XmlAttribute(name = "Noon")
    private String noon;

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
     * Gets the value of the morning property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getMorning() {
        return morning;
    }

    /**
     * Sets the value of the morning property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setMorning(String value) {
        this.morning = value;
    }

    /**
     * Gets the value of the morningFrom property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getMorningFrom() {
        return morningFrom;
    }

    /**
     * Sets the value of the morningFrom property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setMorningFrom(String value) {
        this.morningFrom = value;
    }

    /**
     * Gets the value of the afternoonFrom property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAfternoonFrom() {
        return afternoonFrom;
    }

    /**
     * Sets the value of the afternoonFrom property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAfternoonFrom(String value) {
        this.afternoonFrom = value;
    }

    /**
     * Gets the value of the noon property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getNoon() {
        return noon;
    }

    /**
     * Sets the value of the noon property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setNoon(String value) {
        this.noon = value;
    }

}
