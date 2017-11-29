package com.marksandspencer.extractor.domain.kafka;

import com.marksandspencer.extractor.domain.kafka.location.times.GoodsReceipt;
import com.marksandspencer.extractor.domain.kafka.location.times.TradingHoursException;
import com.thoughtworks.xstream.annotations.XStreamAlias;
import com.thoughtworks.xstream.annotations.XStreamImplicit;

import java.util.List;

@XStreamAlias("MnSDocument")
public class SiteCdf {

    @XStreamAlias("Header")
    private Header header;

    @XStreamAlias("Payload")
    private Payload payload;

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

        @XStreamAlias("GoodsReceipt")
        private GoodsReceipt goodsReceipt;

        @XStreamImplicit(itemFieldName = "TradingHoursException")
        private List<TradingHoursException> tradingHoursExceptions;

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

        public GoodsReceipt getGoodsReceipt() {
            return goodsReceipt;
        }

        public void setGoodsReceipt(final GoodsReceipt goodsReceipt) {
            this.goodsReceipt = goodsReceipt;
        }

        public List<TradingHoursException> getTradingHoursExceptions() {
            return tradingHoursExceptions;
        }

        public void setTradingHoursExceptions(final List<TradingHoursException> tradingHoursExceptions) {
            this.tradingHoursExceptions = tradingHoursExceptions;
        }
    }
}
