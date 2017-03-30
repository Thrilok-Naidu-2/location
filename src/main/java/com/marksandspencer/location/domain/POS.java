package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(propOrder = {
        "posOutProfile",
        "posInProfile",
        "posCurrency",
        "assortListProfile"
})
public  class POS {

    @XStreamAlias("POSOutProfile")
    private String posOutProfile;
    @XStreamAlias("POSInProfile")
    private String posInProfile;
    @XStreamAlias("POSCurrency")
    private String posCurrency;
    @XStreamAlias("AssortListProfile")
    private String assortListProfile;

    /**
     * Gets the value of the posOutProfile property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getPOSOutProfile() {
        return posOutProfile;
    }

    /**
     * Sets the value of the posOutProfile property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setPOSOutProfile(String value) {
        this.posOutProfile = value;
    }

    /**
     * Gets the value of the posInProfile property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getPOSInProfile() {
        return posInProfile;
    }

    /**
     * Sets the value of the posInProfile property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setPOSInProfile(String value) {
        this.posInProfile = value;
    }

    /**
     * Gets the value of the posCurrency property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getPOSCurrency() {
        return posCurrency;
    }

    /**
     * Sets the value of the posCurrency property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setPOSCurrency(String value) {
        this.posCurrency = value;
    }

    /**
     * Gets the value of the assortListProfile property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getAssortListProfile() {
        return assortListProfile;
    }

    /**
     * Sets the value of the assortListProfile property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setAssortListProfile(String value) {
        this.assortListProfile = value;
    }

}
