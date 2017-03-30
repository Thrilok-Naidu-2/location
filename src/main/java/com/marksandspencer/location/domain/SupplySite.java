package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.*;
import javax.xml.datatype.XMLGregorianCalendar;

/**
     * <p>Java class for anonymous complex type.
     *
     * <p>The following schema fragment specifies the expected content contained within this class.
     *
     * <pre>
     * &lt;complexType&gt;
     *   &lt;complexContent&gt;
     *     &lt;restriction base="{http://www.w3.org/2001/XMLSchema}anyType"&gt;
     *       &lt;sequence&gt;
     *         &lt;element name="ArticleGrp" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&gt;
     *         &lt;element name="DCValidFromDate" type="{http://www.w3.org/2001/XMLSchema}date" minOccurs="0"/&gt;
     *         &lt;element name="DCValidToDate" type="{http://www.w3.org/2001/XMLSchema}date" minOccurs="0"/&gt;
     *         &lt;element name="DepotSiteCode" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&gt;
     *         &lt;element name="DeptNo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&gt;
     *         &lt;element name="Role" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&gt;
     *         &lt;element name="AltDeptNo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&gt;
     *         &lt;element name="StoreSiteCode" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&gt;
     *         &lt;element name="SupplySiteNo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&gt;
     *         &lt;element name="StoreSiteDeptNo" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&gt;
     *         &lt;element name="StoreSiteRole" type="{http://www.w3.org/2001/XMLSchema}string" minOccurs="0"/&gt;
     *       &lt;/sequence&gt;
     *     &lt;/restriction&gt;
     *   &lt;/complexContent&gt;
     * &lt;/complexType&gt;
     * </pre>
     *
     *
     */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
        "articleGrp",
        "dcValidFromDate",
        "dcValidToDate",
        "depotSiteCode",
        "deptNo",
        "role",
        "altDeptNo",
        "storeSiteCode",
        "supplySiteNo",
        "storeSiteDeptNo",
        "storeSiteRole"
    })
    public  class SupplySite {

        @XStreamAlias("ArticleGrp")
        private String articleGrp;
        @XStreamAlias("DCValidFromDate")
        @XmlSchemaType(name = "date")
        private XMLGregorianCalendar dcValidFromDate;
        @XStreamAlias("DCValidToDate")
        @XmlSchemaType(name = "date")
        private XMLGregorianCalendar dcValidToDate;
        @XStreamAlias("DepotSiteCode")
        private String depotSiteCode;
        @XStreamAlias("DeptNo")
        private String deptNo;
        @XStreamAlias("Role")
        private String role;
        @XStreamAlias("AltDeptNo")
        private String altDeptNo;
        @XStreamAlias("StoreSiteCode")
        private String storeSiteCode;
        @XStreamAlias("SupplySiteNo")
        private String supplySiteNo;
        @XStreamAlias("StoreSiteDeptNo")
        private String storeSiteDeptNo;
        @XStreamAlias("StoreSiteRole")
        private String storeSiteRole;

        /**
         * Gets the value of the articleGrp property.
         *
         * @return
         *     possible object is
         *     {@link String }
         *
         */
        public String getArticleGrp() {
            return articleGrp;
        }

        /**
         * Sets the value of the articleGrp property.
         *
         * @param value
         *     allowed object is
         *     {@link String }
         *
         */
        public void setArticleGrp(String value) {
            this.articleGrp = value;
        }

        /**
         * Gets the value of the dcValidFromDate property.
         *
         * @return
         *     possible object is
         *     {@link XMLGregorianCalendar }
         *
         */
        public XMLGregorianCalendar getDCValidFromDate() {
            return dcValidFromDate;
        }

        /**
         * Sets the value of the dcValidFromDate property.
         *
         * @param value
         *     allowed object is
         *     {@link XMLGregorianCalendar }
         *
         */
        public void setDCValidFromDate(XMLGregorianCalendar value) {
            this.dcValidFromDate = value;
        }

        /**
         * Gets the value of the dcValidToDate property.
         *
         * @return
         *     possible object is
         *     {@link XMLGregorianCalendar }
         *
         */
        public XMLGregorianCalendar getDCValidToDate() {
            return dcValidToDate;
        }

        /**
         * Sets the value of the dcValidToDate property.
         *
         * @param value
         *     allowed object is
         *     {@link XMLGregorianCalendar }
         *
         */
        public void setDCValidToDate(XMLGregorianCalendar value) {
            this.dcValidToDate = value;
        }

        /**
         * Gets the value of the depotSiteCode property.
         *
         * @return
         *     possible object is
         *     {@link String }
         *
         */
        public String getDepotSiteCode() {
            return depotSiteCode;
        }

        /**
         * Sets the value of the depotSiteCode property.
         *
         * @param value
         *     allowed object is
         *     {@link String }
         *
         */
        public void setDepotSiteCode(String value) {
            this.depotSiteCode = value;
        }

        /**
         * Gets the value of the deptNo property.
         *
         * @return
         *     possible object is
         *     {@link String }
         *
         */
        public String getDeptNo() {
            return deptNo;
        }

        /**
         * Sets the value of the deptNo property.
         *
         * @param value
         *     allowed object is
         *     {@link String }
         *
         */
        public void setDeptNo(String value) {
            this.deptNo = value;
        }

        /**
         * Gets the value of the role property.
         *
         * @return
         *     possible object is
         *     {@link String }
         *
         */
        public String getRole() {
            return role;
        }

        /**
         * Sets the value of the role property.
         *
         * @param value
         *     allowed object is
         *     {@link String }
         *
         */
        public void setRole(String value) {
            this.role = value;
        }

        /**
         * Gets the value of the altDeptNo property.
         *
         * @return
         *     possible object is
         *     {@link String }
         *
         */
        public String getAltDeptNo() {
            return altDeptNo;
        }

        /**
         * Sets the value of the altDeptNo property.
         *
         * @param value
         *     allowed object is
         *     {@link String }
         *
         */
        public void setAltDeptNo(String value) {
            this.altDeptNo = value;
        }

        /**
         * Gets the value of the storeSiteCode property.
         *
         * @return
         *     possible object is
         *     {@link String }
         *
         */
        public String getStoreSiteCode() {
            return storeSiteCode;
        }

        /**
         * Sets the value of the storeSiteCode property.
         *
         * @param value
         *     allowed object is
         *     {@link String }
         *
         */
        public void setStoreSiteCode(String value) {
            this.storeSiteCode = value;
        }

        /**
         * Gets the value of the supplySiteNo property.
         *
         * @return
         *     possible object is
         *     {@link String }
         *
         */
        public String getSupplySiteNo() {
            return supplySiteNo;
        }

        /**
         * Sets the value of the supplySiteNo property.
         *
         * @param value
         *     allowed object is
         *     {@link String }
         *
         */
        public void setSupplySiteNo(String value) {
            this.supplySiteNo = value;
        }

        /**
         * Gets the value of the storeSiteDeptNo property.
         *
         * @return
         *     possible object is
         *     {@link String }
         *
         */
        public String getStoreSiteDeptNo() {
            return storeSiteDeptNo;
        }

        /**
         * Sets the value of the storeSiteDeptNo property.
         *
         * @param value
         *     allowed object is
         *     {@link String }
         *
         */
        public void setStoreSiteDeptNo(String value) {
            this.storeSiteDeptNo = value;
        }

        /**
         * Gets the value of the storeSiteRole property.
         *
         * @return
         *     possible object is
         *     {@link String }
         *
         */
        public String getStoreSiteRole() {
            return storeSiteRole;
        }

        /**
         * Sets the value of the storeSiteRole property.
         *
         * @param value
         *     allowed object is
         *     {@link String }
         *
         */
        public void setStoreSiteRole(String value) {
            this.storeSiteRole = value;
        }

    }
