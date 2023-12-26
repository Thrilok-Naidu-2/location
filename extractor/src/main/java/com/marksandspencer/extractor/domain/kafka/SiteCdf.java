package com.marksandspencer.extractor.domain.kafka;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.util.List;

/**
 * Created by c2072347 on 26/04/2017.
 */

@XStreamAlias("MnSDocument")
public class SiteCdf {
    @XStreamAlias("Header")
    private Header header;

    @XStreamAlias("Payload")
    private Payload payload;

    public static class Header {
        @XStreamAlias("CreatedTimestamp")
        private String createdAt;

        @XStreamAlias("MessageId")
        private String messageId;

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }

        public String getMessageId() {
            return messageId;
        }

        public void setMessageId(final String messageId) {
            this.messageId = messageId;
        }
    }

    public static class Payload {

        @XStreamImplicit(itemFieldName = "Site")
        private List<Site> site;

        public List<Site> getSite() {
            return site;
        }

        public void setSite(final List<Site> site) {
            this.site = site;
        }
    }


    public static class Site {
        @XStreamAlias("IntlLocNo1")
        private String intlLocNo1;

        @XStreamAlias("IntLocNo2")
        private String intLocNo2;

        @XStreamAlias("IntLocNoInd")
        private String intLocNoInd;

        @XStreamAlias("StoreTypeCode")
        private String storeTypeCode;

        @XStreamAlias("LocationType")
        private String locationType;

        @XStreamAlias("SiteCat")
        protected String siteCat;

        @XStreamAlias("ClosingDate")
        private String closingDate;

        @XStreamAlias("OpeningDate")
        private String openingDate;

        @XStreamAlias("StoreClass")
        private String storeClass;

        @XStreamAlias("SiteProfile")
        private String siteProfile;

        @XStreamAlias("SiteLatitude")
        private String siteLatitude;

        @XStreamAlias("SiteLongitude")
        private String siteLongitude;

        @XStreamAlias("SalesOrg")
        private String salesOrg;

        @XStreamAlias("DistrChannel")
        private String distrChannel;

        @XStreamAlias("Site")
        private String sapSiteCode;

        @XStreamAlias("HfssFlag")
        private String hfssFlag;

        @XStreamAlias("HfssDate")
        private String hfssDate;

        @XStreamAlias("POS")
        private Pos pos;

        @XStreamAlias("Contacts")
        private Contacts contacts;

        @XStreamAlias("Layout")
        private Layout layout;

        @XStreamAlias("SiteTypePriority")
        private SiteTypePriority siteTypePriority;

        @XStreamImplicit(itemFieldName = "Customer")
        private List<Customer> customers;

        @XStreamImplicit(itemFieldName = "ArticleGroup")
        private List<ArticleGroup> articleGroupList;

        public static class SiteTypePriority {

            // This field is added to identify that product is from C N H
            @XStreamAlias("LocationTypeId")
            private String locationTypeId;

            @XStreamAlias("LocationTypeDesc")
            private String locationTypeDesc;

            public void setLocationTypeId(String locationTypeId) {
                this.locationTypeId = locationTypeId;
            }

            public void setLocationTypeDesc(String locationTypeDesc) {
                this.locationTypeDesc = locationTypeDesc;
            }


            public String getLocationTypeId() {
                return locationTypeId;
            }

            public String getLocationTypeDesc() {
                return locationTypeDesc;
            }
        }

        public static class Pos {
            @XStreamAlias("POSCurrency")
            protected String posCurrency;

            public String getPosCurrency() {
                return posCurrency;
            }

            public void setPosCurrency(final String posCurrency) {
                this.posCurrency = posCurrency;
            }
        }



        public static class Customer {
            @XStreamAlias("Role")
            protected String role;

            @XStreamAlias("DeptNo")
            private String deptNo;

            @XStreamAlias("LastName")
            private String lastName;

            @XStreamImplicit(itemFieldName = "Partner")
            private List<Partner> partners;

            @XStreamAlias("StockMaintainDeptCode")
            private String stockMaintainDeptCode;

            @XStreamAlias("StockMaintainInd")
            private String stockMaintainInd;

            public String getRole() {
                return role;
            }

            public void setRole(final String role) {
                this.role = role;
            }

            public String getDeptNo() {
                return deptNo;
            }

            public void setDeptNo(final String deptNo) {
                this.deptNo = deptNo;
            }

            public String getLastName() {
                return lastName;
            }

            public void setLastName(final String lastName) {
                this.lastName = lastName;
            }

            public List<Partner> getPartners() {
                return partners;
            }

            public void setPartners(List<Partner> partners) {
                this.partners = partners;
            }

            public String getStockMaintainDeptCode() {
                return stockMaintainDeptCode;
            }

            public void setStockMaintainDeptCode(final String stockMaintainDeptCode) {
                this.stockMaintainDeptCode = stockMaintainDeptCode;
            }

            public String getStockMaintainInd() {
                return stockMaintainInd;
            }

            public void setStockMaintainInd(final String stockMaintainInd) {
                this.stockMaintainInd = stockMaintainInd;
            }

            public static class Partner {
                
                @XStreamAlias("PartnerFuncCode")
                protected String partnerFuncCode;

                @XStreamAlias("PartnerNo")
                protected String partnerNo;

                public String getPartnerFuncCode() {
                    return partnerFuncCode;
                }

                public void setPartnerFuncCode(String partnerFuncCode) {
                    this.partnerFuncCode = partnerFuncCode;
                }

                public String getPartnerNo() {
                    return partnerNo;
                }

                public void setPartnerNo(String partnerNo) {
                    this.partnerNo = partnerNo;
                }
            }

        }

        public static class Contacts {
            @XStreamAlias("SupplierName")
            protected String supplierName;

            @XStreamAlias("PartnerName2")
            protected String partnerName2;

            @XStreamAlias("SupplierAliasName")
            protected String supplierAliasName;

            @XStreamAlias("LangKey")
            protected String langKey;

            @XStreamAlias("TelephoneNo")
            protected String telephoneNo;

            @XStreamAlias("Emailid")
            protected String emailId;

            @XStreamAlias("CompanyPostalCode")
            protected String companyPostalCode;

            @XStreamAlias("PostalAddress")
            protected PostalAddress postalAddress;

            public String getSupplierName() {
                return supplierName;
            }

            public void setSupplierName(final String supplierName) {
                this.supplierName = supplierName;
            }

            public String getTelephoneNo() {
                return telephoneNo;
            }

            public void setTelephoneNo(final String telephoneNo) {
                this.telephoneNo = telephoneNo;
            }

            public String getEmailId() {
                return emailId;
            }

            public void setEmailId(final String emailId) {
                this.emailId = emailId;
            }

            public String getCompanyPostalCode() {
                return companyPostalCode;
            }

            public void setCompanyPostalCode(final String companyPostalCode) {
                this.companyPostalCode = companyPostalCode;
            }

            public PostalAddress getPostalAddress() {
                return postalAddress;
            }

            public void setPostalAddress(final PostalAddress postalAddress) {
                this.postalAddress = postalAddress;
            }

            public String getPartnerName2() {
                return partnerName2;
            }

            public void setPartnerName2(final String partnerName2) {
                this.partnerName2 = partnerName2;
            }

            public String getSupplierAliasName() {
                return supplierAliasName;
            }

            public void setSupplierAliasName(final String supplierAliasName) {
                this.supplierAliasName = supplierAliasName;
            }

            public String getLangKey() {
                return langKey;
            }

            public void setLangKey(String langKey) {
                this.langKey = langKey;
            }

            public static class PostalAddress {
                @XStreamAlias("City")
                protected String city;

                @XStreamAlias("CtryCode")
                protected String ctryCode;

                @XStreamAlias("Street")
                protected String street;

                public String getCity() {
                    return city;
                }

                public void setCity(final String city) {
                    this.city = city;
                }

                public String getCtryCode() {
                    return ctryCode;
                }

                public void setCtryCode(final String ctryCode) {
                    this.ctryCode = ctryCode;
                }

                public String getStreet() {
                    return street;
                }

                public void setStreet(final String street) {
                    this.street = street;
                }
            }
        }

        public static class ArticleGroup {

            @XStreamAlias("DeptNo")
            private String deptNo;

            @XStreamAlias("ItemPriceListType")
            private String itemPriceListType;

            public String getDeptNo() {
                return deptNo;
            }

            public void setDeptNo(final String deptNo) {
                this.deptNo = deptNo;
            }

            public String getItemPriceListType() {
                return itemPriceListType;
            }

            public void setItemPriceListType(String itemPriceListType) {
                this.itemPriceListType = itemPriceListType;
            }
        }

        public static class Layout {
            @XStreamAlias("BlockingReason")
            private String blockingReason;

            @XStreamAlias("BlockFromDate")
            private String blockFromDate;

            @XStreamAlias("BlockToDate")
            private String blockToDate;

            public String getBlockingReason() {
                return blockingReason;
            }

            public void setBlockingReason(final String blockingReason) {
                this.blockingReason = blockingReason;
            }

            public String getBlockFromDate() {
                return blockFromDate;
            }

            public void setBlockFromDate(final String blockFromDate) {
                this.blockFromDate = blockFromDate;
            }

            public String getBlockToDate() {
                return blockToDate;
            }

            public void setBlockToDate(final String blockToDate) {
                this.blockToDate = blockToDate;
            }
        }


        public String getIntlLocNo1() {
            return intlLocNo1;
        }

        public void setIntlLocNo1(final String intlLocNo1) {
            this.intlLocNo1 = intlLocNo1;
        }

        public String getIntLocNo2() {
            return intLocNo2;
        }

        public void setIntLocNo2(final String intLocNo2) {
            this.intLocNo2 = intLocNo2;
        }

        public String getIntLocNoInd() {
            return intLocNoInd;
        }

        public void setIntLocNoInd(final String intLocNoInd) {
            this.intLocNoInd = intLocNoInd;
        }

        public String getSiteCat() {
            return siteCat;
        }

        public void setSiteCat(final String siteCat) {
            this.siteCat = siteCat;
        }

        public String getClosingDate() {
            return closingDate;
        }

        public void setClosingDate(final String closingDate) {
            this.closingDate = closingDate;
        }

        public String getOpeningDate() {
            return openingDate;
        }

        public void setOpeningDate(final String openingDate) {
            this.openingDate = openingDate;
        }

        public String getHfssFlag() {
            return hfssFlag;
        }

        public void setHfssFlag(String hfssFlag) {
            this.hfssFlag = hfssFlag;
        }

        public String getHfssDate() {
            return hfssDate;
        }

        public void setHfssDate(String hfssDate) {
            this.hfssDate = hfssDate;
        }

        public Pos getPos() {
            return pos;
        }

        public void setPos(final Pos pos) {
            this.pos = pos;
        }

        public Contacts getContacts() {
            return contacts;
        }

        public void setContacts(final Contacts contacts) {
            this.contacts = contacts;
        }

        public Layout getLayout() {
            return layout;
        }

        public void setLayout(final Layout layout) {
            this.layout = layout;
        }

        public List<Customer> getCustomers() {
            return customers;
        }

        public void setCustomers(List<Customer> customers) {
            this.customers = customers;
        }

        public List<ArticleGroup> getArticleGroupList() {
            return articleGroupList;
        }

        public void setArticleGroupList(final List<ArticleGroup> articleGroupList) {
            this.articleGroupList = articleGroupList;
        }

        public String getSiteProfile() {
            return siteProfile;
        }

        public void setSiteProfile(final String siteProfile) {
            this.siteProfile = siteProfile;
        }

        public String getStoreClass() {
            return storeClass;
        }

        public void setStoreClass(final String storeClass) {
            this.storeClass = storeClass;
        }

        public String getSiteLatitude() {
            return siteLatitude;
        }

        public void setSiteLatitude(final String siteLatitude) {
            this.siteLatitude = siteLatitude;
        }

        public String getStoreTypeCode() {
            return storeTypeCode;
        }

        public void setStoreTypeCode(String storeTypeCode) {
            this.storeTypeCode = storeTypeCode;
        }

        public String getLocationType() {
            return locationType;
        }

        public void setLocationType(String locationType) {
            this.locationType = locationType;
        }

        public String getSiteLongitude() {
            return siteLongitude;
        }

        public void setSiteLongitude(final String siteLongitude) {
            this.siteLongitude = siteLongitude;
        }

        public String getSalesOrg() {
            return salesOrg;
        }

        public void setSalesOrg(String salesOrg) {
            this.salesOrg = salesOrg;
        }

        public String getDistrChannel() {
            return distrChannel;
        }

        public void setDistrChannel(String distrChannel) {
            this.distrChannel = distrChannel;
        }

        public SiteTypePriority getSiteTypePriority() {
            return siteTypePriority;
        }

        public void setSiteTypePriority(SiteTypePriority siteTypePriority) {
            this.siteTypePriority = siteTypePriority;
        }

        public String getSapSiteCode() {
            return sapSiteCode;
        }

        public void setSapSiteCode(final String sapSiteCode) {
            this.sapSiteCode = sapSiteCode;
        }
    }

    public Header getHeader() {
        return header;
    }

    public void setHeader(final Header header) {
        this.header = header;
    }

    public Payload getPayload() {
        return payload;
    }

    public void setPayload(final Payload payload) {
        this.payload = payload;
    }


}
