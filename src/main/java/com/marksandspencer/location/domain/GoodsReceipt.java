package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType (name = "GoodsReceipt", propOrder =
        {
        "goodsReceiptHrs",
        "validity"
        })
public  class GoodsReceipt {

    @XStreamAlias("GoodsReceiptHrs")
    private String goodsReceiptHrs;

    @XStreamAlias("Validity")
    public  Validity validity;

    /**
     * Gets the value of the goodsReceiptHrs property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getGoodsReceiptHrs() {
        return goodsReceiptHrs;
    }

    /**
     * Sets the value of the goodsReceiptHrs property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setGoodsReceiptHrs(final String value) {
        this.goodsReceiptHrs = value;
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
