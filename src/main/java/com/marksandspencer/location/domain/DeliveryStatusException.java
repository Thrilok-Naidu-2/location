package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.*;
import javax.xml.datatype.XMLGregorianCalendar;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DeliveryStatusException", propOrder = {
        "validFromDate",
        "validToDate",
        "deliveryStatus"
})
public  class DeliveryStatusException {

    //TODO
    @XStreamAlias("ValidFromDate")
    @XmlSchemaType(name = "date")
    private XMLGregorianCalendar validFromDate;
    @XStreamAlias("ValidToDate")
    @XmlSchemaType(name = "date")
    private XMLGregorianCalendar validToDate;
    @XStreamAlias("DeliveryStatus")
    private String deliveryStatus;

    /**
     * Gets the value of the validFromDate property.
     *
     * @return possible object is
     * {@link XMLGregorianCalendar }
     */
    public XMLGregorianCalendar getValidFromDate() {
        return validFromDate;
    }

    /**
     * Sets the value of the validFromDate property.
     *
     * @param value allowed object is
     *              {@link XMLGregorianCalendar }
     */
    public void setValidFromDate(XMLGregorianCalendar value) {
        this.validFromDate = value;
    }

    /**
     * Gets the value of the validToDate property.
     *
     * @return possible object is
     * {@link XMLGregorianCalendar }
     */
    public XMLGregorianCalendar getValidToDate() {
        return validToDate;
    }

    /**
     * Sets the value of the validToDate property.
     *
     * @param value allowed object is
     *              {@link XMLGregorianCalendar }
     */
    public void setValidToDate(XMLGregorianCalendar value) {
        this.validToDate = value;
    }

    /**
     * Gets the value of the deliveryStatus property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    /**
     * Sets the value of the deliveryStatus property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setDeliveryStatus(String value) {
        this.deliveryStatus = value;
    }



    }
