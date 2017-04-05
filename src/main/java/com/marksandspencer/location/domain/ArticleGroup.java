package com.marksandspencer.location.domain;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlType;


@XmlAccessorType(XmlAccessType.FIELD)
@XStreamAlias("ArticleGroup")
@XmlType(name = "ArticleGroup",
        propOrder =
        {
        "deptNo",
        "itemPriceListType",
        "assortmentLength",
        "price",
        "articleGrpExcludeInd",
        "pricingStrategy",
        "replenishReqmtGrp",
        "storeProcureProfile",
        "retailRevalProfile",
        "invMgmtExceptionInd",
        "articleGrpArticle"
        }
        )

public  class ArticleGroup {

    @XStreamAlias("DeptNo")
    private String deptNo;

    @XStreamAlias("ItemPriceListType")
    private String itemPriceListType;

    @XStreamAlias("AssortmentLength")
    private String assortmentLength;

    @XStreamAlias("Price")
    private String price;

    @XStreamAlias("ArticleGrpExcludeInd")
    private String articleGrpExcludeInd;

    @XStreamAlias("PricingStrategy")
    private String pricingStrategy;

    @XStreamAlias("ReplenishReqmtGrp")
    private String replenishReqmtGrp;

    @XStreamAlias("StoreProcureProfile")
    private String storeProcureProfile;

    @XStreamAlias("RetailRevalProfile")
    private String retailRevalProfile;

    @XStreamAlias("InvMgmtExceptionInd")
    private String invMgmtExceptionInd;

    @XStreamAlias("ArticleGrpArticle")
    private String articleGrpArticle;


    public String getDeptNo() {
        return deptNo;
    }


    public void setDeptNo(final String value) {
        this.deptNo = value;
    }


    public String getItemPriceListType() {
        return itemPriceListType;
    }


    public void setItemPriceListType(final String value) {
        this.itemPriceListType = value;
    }


    public String getAssortmentLength() {
        return assortmentLength;
    }


    public void setAssortmentLength(final String value) {
        this.assortmentLength = value;
    }


    public String getPrice() {
        return price;
    }

    public void setPrice(final String value) {
        this.price = value;
    }


    public String getArticleGrpExcludeInd() {
        return articleGrpExcludeInd;
    }


    public void setArticleGrpExcludeInd(final String value) {
        this.articleGrpExcludeInd = value;
    }


    public String getPricingStrategy() {
        return pricingStrategy;
    }


    public void setPricingStrategy(final String value) {
        this.pricingStrategy = value;
    }


    public String getReplenishReqmtGrp() {
        return replenishReqmtGrp;
    }


    public void setReplenishReqmtGrp(final String value) {
        this.replenishReqmtGrp = value;
    }


    public String getStoreProcureProfile() {
        return storeProcureProfile;
    }


    public void setStoreProcureProfile(final String value) {
        this.storeProcureProfile = value;
    }


    public String getRetailRevalProfile() {
        return retailRevalProfile;
    }


    public void setRetailRevalProfile(final String value) {
        this.retailRevalProfile = value;
    }


    public String getInvMgmtExceptionInd() {
        return invMgmtExceptionInd;
    }


    public void setInvMgmtExceptionInd(final String value) {
        this.invMgmtExceptionInd = value;
    }


    public String getArticleGrpArticle() {
        return articleGrpArticle;
    }


    public void setArticleGrpArticle(final String value) {
        this.articleGrpArticle = value;
    }

}

