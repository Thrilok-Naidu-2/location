package com.marksandspencer.dataextract.domain.response;


import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamAsAttribute;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;

@XmlAccessorType(XmlAccessType.FIELD)
public class DayOfWeek {

    @XStreamAlias("Morning")
    @XStreamAsAttribute
    private String morning;

    @XStreamAlias("MorningFrom")
    @XStreamAsAttribute
    private String morningFrom;

    @XStreamAlias("AfternoonFrom")
    @XStreamAsAttribute
    private String afternoonFrom;

    @XStreamAlias("Noon")
    @XStreamAsAttribute
    private String noon;

    /**
     * Gets the value of the morning property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getMorning() {
        return morning;
    }

    /**
     * Sets the value of the morning property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setMorning(final String value) {
        this.morning = value;
    }

    /**
     * Gets the value of the morningFrom property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getMorningFrom() {
        return morningFrom;
    }

    /**
     * Sets the value of the morningFrom property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setMorningFrom(final String value) {
        this.morningFrom = value;
    }

    /**
     * Gets the value of the afternoonFrom property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getAfternoonFrom() {
        return afternoonFrom;
    }

    /**
     * Sets the value of the afternoonFrom property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setAfternoonFrom(final String value) {
        this.afternoonFrom = value;
    }

    /**
     * Gets the value of the noon property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getNoon() {
        return noon;
    }

    /**
     * Sets the value of the noon property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setNoon(final String value) {
        this.noon = value;
    }

}
