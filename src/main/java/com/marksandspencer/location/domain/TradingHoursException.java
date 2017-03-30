package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.*;
import javax.xml.datatype.XMLGregorianCalendar;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "TradingHoursException", propOrder = {
        "validFromDate",
        "validToDate",
        "validity"
})
public  class TradingHoursException {

    @XStreamAlias("ValidFromDate")
    @XmlSchemaType(name = "date")
    private XMLGregorianCalendar validFromDate;
    @XStreamAlias("ValidToDate")
    @XmlSchemaType(name = "date")
    private XMLGregorianCalendar validToDate;
    //TODO add required tag
    @XStreamAlias("Validity")
    private Validity validity;

    /**
     * Gets the value of the validFromDate property.
     *
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *
     */
    public XMLGregorianCalendar getValidFromDate() {
        return validFromDate;
    }

    /**
     * Sets the value of the validFromDate property.
     *
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *
     */
    public void setValidFromDate(XMLGregorianCalendar value) {
        this.validFromDate = value;
    }

    /**
     * Gets the value of the validToDate property.
     *
     * @return
     *     possible object is
     *     {@link XMLGregorianCalendar }
     *
     */
    public XMLGregorianCalendar getValidToDate() {
        return validToDate;
    }

    /**
     * Sets the value of the validToDate property.
     *
     * @param value
     *     allowed object is
     *     {@link XMLGregorianCalendar }
     *
     */
    public void setValidToDate(XMLGregorianCalendar value) {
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
    public void setValidity(Validity value) {
        this.validity = value;
    }




}
