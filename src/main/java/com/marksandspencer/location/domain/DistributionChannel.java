package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DistributionChannel", propOrder = {
        "salesOffice",
        "salesOrg",
        "distrChannel"
})
public  class DistributionChannel {
    @XStreamAlias("SalesOffice")
    private String salesOffice;
    @XStreamImplicit(itemFieldName="SalesOrg")
    private List<String> salesOrg;
    @XStreamImplicit(itemFieldName="DistrChannel")
    private List<String> distrChannel;

        /**
         * Gets the value of the salesOffice property.
         *
         * @return
         *     possible object is
         *     {@link String }
         *
         */
        public String getSalesOffice() {
            return salesOffice;
        }

        /**
         * Sets the value of the salesOffice property.
         *
         * @param value
         *     allowed object is
         *     {@link String }
         *
         */
        public void setSalesOffice(String value) {
            this.salesOffice = value;
        }

        /**
         * Gets the value of the salesOrg property.
         *
         * <p>
         * This accessor method returns a reference to the live list,
         * not a snapshot. Therefore any modification you make to the
         * returned list will be present inside the JAXB object.
         * This is why there is not a <CODE>set</CODE> method for the salesOrg property.
         *
         * <p>
         * For example, to add a new item, do as follows:
         * <pre>
         *    getSalesOrg().add(newItem);
         * </pre>
         *
         *
         * <p>
         * Objects of the following type(s) are allowed in the list
         * {@link String }
         *
         *
         */
        public List<String> getSalesOrg() {
            if (salesOrg == null) {
                salesOrg = new ArrayList<String>();
            }
            return this.salesOrg;
        }

        /**
         * Gets the value of the distrChannel property.
         *
         * <p>
         * This accessor method returns a reference to the live list,
         * not a snapshot. Therefore any modification you make to the
         * returned list will be present inside the JAXB object.
         * This is why there is not a <CODE>set</CODE> method for the distrChannel property.
         *
         * <p>
         * For example, to add a new item, do as follows:
         * <pre>
         *    getDistrChannel().add(newItem);
         * </pre>
         *
         *
         * <p>
         * Objects of the following type(s) are allowed in the list
         * {@link String }
         *
         *
         */
        public List<String> getDistrChannel() {
            if (distrChannel == null) {
                distrChannel = new ArrayList<String>();
            }
            return this.distrChannel;
        }

}
