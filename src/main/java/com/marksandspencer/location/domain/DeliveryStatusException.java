package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import java.time.LocalDate;
import java.util.Date;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType (name = "DeliveryStatusException", propOrder =
        {
        "validFromDate",
        "validToDate",
        "deliveryStatus"
        })
public  class DeliveryStatusException {

    //TODO
    @XStreamAlias("ValidFromDate")
    @XmlSchemaType(name = "date")
    private LocalDate validFromDate;

    @XStreamAlias("ValidToDate")
    @XmlSchemaType(name = "date")
    private LocalDate validToDate;

    @XStreamAlias("DeliveryStatus")
    private String deliveryStatus;

    /**
     * Gets the value of the validFromDate property.
     *
     * @return possible object is
     * {@link Date }
     */
    public LocalDate getValidFromDate() {
        return validFromDate;
    }

    /**
     * Sets the value of the validFromDate property.
     *
     * @param value allowed object is
     *              {@link Date }
     */
    public void setValidFromDate(final LocalDate value) {
        this.validFromDate = value;
    }

    /**
     * Gets the value of the validToDate property.
     *
     * @return possible object is
     * {@link Date }
     */
    public LocalDate getValidToDate() {
        return validToDate;
    }

    /**
     * Sets the value of the validToDate property.
     *
     * @param value allowed object is
     *              {@link Date }
     */
    public void setValidToDate(final LocalDate value) {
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
    public void setDeliveryStatus(final String value) {
        this.deliveryStatus = value;
    }



}
