package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Listing", propOrder = {
        "listingConditionInd",
        "subseqListingInd",
        "listingProcedure",
        "listingRule"
})
public  class Listing {

    @XStreamAlias("ListingConditionInd")
    private String listingConditionInd;
    @XStreamAlias("SubseqListingInd")
    private String subseqListingInd;
    @XStreamAlias("ListingProcedure")
    private String listingProcedure;
    @XStreamAlias("ListingRule")
    private String listingRule;

    /**
     * Gets the value of the listingConditionInd property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getListingConditionInd() {
        return listingConditionInd;
    }

    /**
     * Sets the value of the listingConditionInd property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setListingConditionInd(String value) {
        this.listingConditionInd = value;
    }

    /**
     * Gets the value of the subseqListingInd property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getSubseqListingInd() {
        return subseqListingInd;
    }

    /**
     * Sets the value of the subseqListingInd property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setSubseqListingInd(String value) {
        this.subseqListingInd = value;
    }

    /**
     * Gets the value of the listingProcedure property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getListingProcedure() {
        return listingProcedure;
    }

    /**
     * Sets the value of the listingProcedure property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setListingProcedure(String value) {
        this.listingProcedure = value;
    }

    /**
     * Gets the value of the listingRule property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getListingRule() {
        return listingRule;
    }

    /**
     * Sets the value of the listingRule property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setListingRule(String value) {
        this.listingRule = value;
    }

}
