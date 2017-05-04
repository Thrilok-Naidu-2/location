package com.marksandspencer.extractor.domain.kafka;

import com.thoughtworks.xstream.annotations.XStreamAlias;

import javax.xml.bind.annotation.XmlSchemaType;
import java.time.LocalDate;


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

        public String getCreatedAt() {
            return createdAt;
        }

        public void setCreatedAt(final String createdAt) {
            this.createdAt = createdAt;
        }
    }

    public static class Payload {
        @XStreamAlias("Site")
        private Site site;

        public Site getSite() {
            return site;
        }

        public void setSite(final Site site) {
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

        @XStreamAlias("SiteCat")
        protected String siteCat;

        @XmlSchemaType(name = "date")
        @XStreamAlias("ClosingDate")
        private LocalDate closingDate;

        @XmlSchemaType(name = "date")
        @XStreamAlias("OpeningDate")
        private LocalDate openingDate;

        @XStreamAlias("POS")
        private  Pos pos;

        @XStreamAlias("Contacts")
        private Contacts contacts;

        @XStreamAlias("Layout")
        private Layout layout;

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

        public static class Contacts {
            @XStreamAlias("SupplierName")
            protected String supplierName;

            public String getSupplierName() {
                return supplierName;
            }

            public void setSupplierName(final String supplierName) {
                this.supplierName = supplierName;
            }
        }


        public static class Layout {
            @XStreamAlias("BlockingReason")
            private String blockingReason;

            public String getBlockingReason() {
                return blockingReason;
            }

            public void setBlockingReason(final String blockingReason) {
                this.blockingReason = blockingReason;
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

        public LocalDate getClosingDate() {
            return closingDate;
        }

        public void setClosingDate(final LocalDate closingDate) {
            this.closingDate = closingDate;
        }

        public LocalDate getOpeningDate() {
            return openingDate;
        }

        public void setOpeningDate(final LocalDate openingDate) {
            this.openingDate = openingDate;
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
