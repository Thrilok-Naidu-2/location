package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlSchemaType;
import javax.xml.bind.annotation.XmlType;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "Customer" , propOrder =
        {
        "bankCtryCode",
        "bankCode",
        "bankAccNo",
        "companyCode",
        "reconAccNo",
        "sortKey",
        "cashMgmtGrp",
        "paymentTerms",
        "taxClassificationInd",
        "priceGrp",
        "pricingProcInd",
        "partnerFuncCode",
        "custNo",
        "changeStartDate",
        "changeEndDate",
        "deliveryMethod",
        "priceListType",
        "supplyingSite",
        "lifeCaptureInd",
        "deptNo",
        "role",
        "lastName",
        "validFromDate",
        "validToDate",
        "supplySiteDeptCode",
        "stockMaintainDeptCode",
        "stockMaintainInd",
        "rdcCode",
        "accountGrp",
        "partner"
        })
public  class Customer {

    @XStreamAlias("BankCtryCode")
    private String bankCtryCode;

    @XStreamAlias("BankCode")
    private String bankCode;

    @XStreamAlias("BankAccNo")
    private String bankAccNo;

    @XStreamAlias("CompanyCode")
    private String companyCode;

    @XStreamAlias("ReconAccNo")
    private String reconAccNo;

    @XStreamAlias("SortKey")
    private String sortKey;

    @XStreamAlias("CashMgmtGrp")
    private String cashMgmtGrp;

    @XStreamAlias("PaymentTerms")
    private String paymentTerms;

    @XStreamAlias("TaxClassificationInd")
    private String taxClassificationInd;

    @XStreamAlias("PriceGrp")
    private String priceGrp;

    @XStreamAlias("PricingProcInd")
    private String pricingProcInd;

    @XStreamAlias("PartnerFuncCode")
    private String partnerFuncCode;

    @XStreamAlias("CustNo")
    private String custNo;

    @XStreamAlias("ChangeStartDate")
    @XmlSchemaType(name = "date")
    private LocalDate changeStartDate;

    @XStreamAlias("ChangeEndDate")
    @XmlSchemaType(name = "date")
    private LocalDate changeEndDate;

    @XStreamAlias("DeliveryMethod")
    private String deliveryMethod;

    @XStreamAlias("PriceListType")
    private String priceListType;

    @XStreamAlias("SupplyingSite")
    private String supplyingSite;

    @XStreamAlias("LifeCaptureInd")
    private String lifeCaptureInd;

    @XStreamAlias("DeptNo")
    private String deptNo;

    @XStreamAlias("Role")
    private String role;

    @XStreamAlias("LastName")
    private String lastName;

    @XStreamAlias("ValidFromDate")
    @XmlSchemaType(name = "date")
    private LocalDate validFromDate;

    @XStreamAlias("ValidToDate")
    @XmlSchemaType(name = "date")
    private LocalDate validToDate;

    @XStreamAlias("SupplySiteDeptCode")
    private String supplySiteDeptCode;

    @XStreamAlias("StockMaintainDeptCode")
    private String stockMaintainDeptCode;

    @XStreamAlias("StockMaintainInd")
    private String stockMaintainInd;

    @XStreamAlias("RDCCode")
    private String rdcCode;

    @XStreamAlias("AccountGrp")
    private String accountGrp;

    @XStreamImplicit(itemFieldName = "Partner")
    private List<Partner> partner;

    /**
     * Gets the value of the bankCtryCode property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getBankCtryCode() {
        return bankCtryCode;
    }

    /**
     * Sets the value of the bankCtryCode property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setBankCtryCode(final String value) {
        this.bankCtryCode = value;
    }

    /**
     * Gets the value of the bankCode property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getBankCode() {
        return bankCode;
    }

    /**
     * Sets the value of the bankCode property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setBankCode(final String value) {
        this.bankCode = value;
    }

    /**
     * Gets the value of the bankAccNo property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getBankAccNo() {
        return bankAccNo;
    }

    /**
     * Sets the value of the bankAccNo property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setBankAccNo(final String value) {
        this.bankAccNo = value;
    }

    /**
     * Gets the value of the companyCode property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getCompanyCode() {
        return companyCode;
    }

    /**
     * Sets the value of the companyCode property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setCompanyCode(final String value) {
        this.companyCode = value;
    }

    /**
     * Gets the value of the reconAccNo property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getReconAccNo() {
        return reconAccNo;
    }

    /**
     * Sets the value of the reconAccNo property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setReconAccNo(final String value) {
        this.reconAccNo = value;
    }

    /**
     * Gets the value of the sortKey property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getSortKey() {
        return sortKey;
    }

    /**
     * Sets the value of the sortKey property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setSortKey(final String value) {
        this.sortKey = value;
    }

    /**
     * Gets the value of the cashMgmtGrp property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getCashMgmtGrp() {
        return cashMgmtGrp;
    }

    /**
     * Sets the value of the cashMgmtGrp property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setCashMgmtGrp(final String value) {
        this.cashMgmtGrp = value;
    }

    /**
     * Gets the value of the paymentTerms property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getPaymentTerms() {
        return paymentTerms;
    }

    /**
     * Sets the value of the paymentTerms property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setPaymentTerms(final String value) {
        this.paymentTerms = value;
    }

    /**
     * Gets the value of the taxClassificationInd property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getTaxClassificationInd() {
        return taxClassificationInd;
    }

    /**
     * Sets the value of the taxClassificationInd property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setTaxClassificationInd(final String value) {
        this.taxClassificationInd = value;
    }

    /**
     * Gets the value of the priceGrp property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getPriceGrp() {
        return priceGrp;
    }

    /**
     * Sets the value of the priceGrp property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setPriceGrp(final String value) {
        this.priceGrp = value;
    }

    /**
     * Gets the value of the pricingProcInd property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getPricingProcInd() {
        return pricingProcInd;
    }

    /**
     * Sets the value of the pricingProcInd property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setPricingProcInd(final String value) {
        this.pricingProcInd = value;
    }

    /**
     * Gets the value of the partnerFuncCode property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getPartnerFuncCode() {
        return partnerFuncCode;
    }

    /**
     * Sets the value of the partnerFuncCode property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setPartnerFuncCode(final String value) {
        this.partnerFuncCode = value;
    }

    /**
     * Gets the value of the custNo property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getCustNo() {
        return custNo;
    }

    /**
     * Sets the value of the custNo property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setCustNo(final String value) {
        this.custNo = value;
    }

    /**
     * Gets the value of the changeStartDate property.
     *
     * @return possible object is
     * {@link Date }
     */
    public LocalDate getChangeStartDate() {
        return changeStartDate;
    }

    /**
     * Sets the value of the changeStartDate property.
     *
     * @param value allowed object is
     *              {@link Date }
     */
    public void setChangeStartDate(final LocalDate value) {
        this.changeStartDate = value;
    }

    /**
     * Gets the value of the changeEndDate property.
     *
     * @return possible object is
     * {@link Date }
     */
    public LocalDate getChangeEndDate() {
        return changeEndDate;
    }

    /**
     * Sets the value of the changeEndDate property.
     *
     * @param value allowed object is
     *              {@link Date }
     */
    public void setChangeEndDate(final LocalDate value) {
        this.changeEndDate = value;
    }

    /**
     * Gets the value of the deliveryMethod property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getDeliveryMethod() {
        return deliveryMethod;
    }

    /**
     * Sets the value of the deliveryMethod property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setDeliveryMethod(final String value) {
        this.deliveryMethod = value;
    }

    /**
     * Gets the value of the priceListType property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getPriceListType() {
        return priceListType;
    }

    /**
     * Sets the value of the priceListType property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setPriceListType(final String value) {
        this.priceListType = value;
    }

    /**
     * Gets the value of the supplyingSite property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getSupplyingSite() {
        return supplyingSite;
    }

    /**
     * Sets the value of the supplyingSite property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setSupplyingSite(final String value) {
        this.supplyingSite = value;
    }

    /**
     * Gets the value of the lifeCaptureInd property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getLifeCaptureInd() {
        return lifeCaptureInd;
    }

    /**
     * Sets the value of the lifeCaptureInd property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setLifeCaptureInd(final String value) {
        this.lifeCaptureInd = value;
    }

    /**
     * Gets the value of the deptNo property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getDeptNo() {
        return deptNo;
    }

    /**
     * Sets the value of the deptNo property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setDeptNo(final String value) {
        this.deptNo = value;
    }

    /**
     * Gets the value of the role property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getRole() {
        return role;
    }

    /**
     * Sets the value of the role property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setRole(final String value) {
        this.role = value;
    }

    /**
     * Gets the value of the lastName property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the value of the lastName property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setLastName(final String value) {
        this.lastName = value;
    }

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
     * Gets the value of the supplySiteDeptCode property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getSupplySiteDeptCode() {
        return supplySiteDeptCode;
    }

    /**
     * Sets the value of the supplySiteDeptCode property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setSupplySiteDeptCode(final String value) {
        this.supplySiteDeptCode = value;
    }

    /**
     * Gets the value of the stockMaintainDeptCode property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getStockMaintainDeptCode() {
        return stockMaintainDeptCode;
    }

    /**
     * Sets the value of the stockMaintainDeptCode property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setStockMaintainDeptCode(final String value) {
        this.stockMaintainDeptCode = value;
    }

    /**
     * Gets the value of the stockMaintainInd property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getStockMaintainInd() {
        return stockMaintainInd;
    }

    /**
     * Sets the value of the stockMaintainInd property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setStockMaintainInd(final String value) {
        this.stockMaintainInd = value;
    }

    /**
     * Gets the value of the rdcCode property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getRdcCode() {
        return rdcCode;
    }

    /**
     * Sets the value of the rdcCode property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setRdcCode(final String value) {
        this.rdcCode = value;
    }

    /**
     * Gets the value of the accountGrp property.
     *
     * @return possible object is
     * {@link String }
     */
    public String getAccountGrp() {
        return accountGrp;
    }

    /**
     * Sets the value of the accountGrp property.
     *
     * @param value allowed object is
     *              {@link String }
     */
    public void setAccountGrp(final String value) {
        this.accountGrp = value;
    }

    /**
     * Gets the value of the partner property.
     */
    public List<Partner> getPartner() {
        if (partner == null) {
            partner = new ArrayList<Partner>();
        }
        return this.partner;
    }

}

