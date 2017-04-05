package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import java.time.LocalDate;
import java.util.Date;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "TradingHoursException", propOrder =
        {
        "validFromDate",
        "validToDate",
        "validity"
        })
public  class TradingHoursException {

    @XStreamAlias("ValidFromDate")
    @XmlSchemaType(name = "date")
    private LocalDate validFromDate;

    @XStreamAlias("ValidToDate")
    @XmlSchemaType(name = "date")
    private LocalDate validToDate;

    //TODO add required tag
    @XStreamAlias("Validity")
    private Validity validity;

    /**
     * Gets the value of the validFromDate property.
     *
     * @return
     *     possible object is
     *     {@link Date }
     *
     */
    public LocalDate getValidFromDate() {
        return validFromDate;
    }

    /**
     * Sets the value of the validFromDate property.
     *
     * @param value
     *     allowed object is
     *     {@link Date }
     *
     */
    public void setValidFromDate(final LocalDate value) {
        this.validFromDate = value;
    }

    /**
     * Gets the value of the validToDate property.
     *
     * @return
     *     possible object is
     *     {@link Date }
     *
     */
    public LocalDate getValidToDate() {
        return validToDate;
    }

    /**
     * Sets the value of the validToDate property.
     *
     * @param value
     *     allowed object is
     *     {@link Date }
     *
     */
    public void setValidToDate(final LocalDate value) {
        this.validToDate = value;
    }

    /**
     * Gets the value of the validity property.
     *
     * @return
     *     possible object is
     *     {@link Validity }
     *
     */
    public Validity getValidity() {
        return validity;
    }

    /**
     * Sets the value of the validity property.
     *
     * @param value
     *     allowed object is
     *     {@link Validity }
     *
     */
    public void setValidity(final Validity value) {
        this.validity = value;
    }




}
