package com.marksandspencer.extractor.domain.kafka;

import com.marksandspencer.extractor.domain.kafka.I005Message.Header;
import com.marksandspencer.extractor.domain.kafka.I005Message.Payload;
import com.marksandspencer.extractor.domain.kafka.I005Message.Site;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.util.Arrays.asList;
import static java.util.Arrays.stream;

public class I005MessageFactory {

    public static I005Message i005_message(Header header, Payload payload) {
        return new I005Message(header, payload);
    }

    public static I005Message i005_message(String createdAt, String messageId, Site... sites) {
        return i005_message(i005_header(createdAt, messageId), i005_payload(sites));
    }

    public static Header i005_header(String createdAt, String messageId) {
        return new Header(createdAt, messageId);
    }

    public static Payload i005_payload(Site... sites) {
        return new Payload(asList(sites));
    }

    public static String i005_createdAt(String createdAt) {
        return createdAt;
    }

    public static String i005_messageId(String messageId) {
        return messageId;
    }

    public static Site i005_site(SiteId siteId, GoodsReceipt base, TradingHoursExceptionKafka... exceptions) {
        return new Site(siteId.getIntlLocNo1(), siteId.getIntLocNo2(), siteId.getIntLocNoInd(), base, asNoNullsList(exceptions));
    }

    public static SiteId i005_siteId(String intlLocNo1, String intLocNo2, String intLocNoInd) {
        return new SiteId(intlLocNo1, intLocNo2, intLocNoInd);
    }

    public static GoodsReceipt i005_base(TimeRange sunday, TimeRange monday, TimeRange tuesday, TimeRange wednesday, TimeRange thursday, TimeRange friday, TimeRange saturday) {
        return new GoodsReceipt(new Validity(sunday, monday, tuesday, wednesday, thursday, friday, saturday));
    }

    public static TradingHoursExceptionKafka i005_exception(String validFrom, String validTo, TimeRange sunday, TimeRange monday, TimeRange tuesday, TimeRange wednesday, TimeRange thursday, TimeRange friday, TimeRange saturday) {
        return new TradingHoursExceptionKafka(validFrom, validTo, new Validity(sunday, monday, tuesday, wednesday, thursday, friday, saturday));
    }

    public static String i005_validFrom(String validFrom) {
        return validFrom;
    }

    public static String i005_validTo(String validTo) {
        return validTo;
    }

    public static TimeRange i005_sunday(String from, String to) {
        return timeRange(from, to);
    }

    public static TimeRange i005_monday(String from, String to) {
        return timeRange(from, to);
    }

    public static TimeRange i005_tuesday(String from, String to) {
        return timeRange(from, to);
    }

    public static TimeRange i005_wednesday(String from, String to) {
        return timeRange(from, to);
    }

    public static TimeRange i005_thursday(String from, String to) {
        return timeRange(from, to);
    }

    public static TimeRange i005_friday(String from, String to) {
        return timeRange(from, to);
    }

    public static TimeRange i005_saturday(String from, String to) {
        return timeRange(from, to);
    }


    private static TimeRange timeRange(String from, String to) {
        return new TimeRange(from, to);
    }

    public static class SiteId {
        private String intlLocNo1;

        private String intLocNo2;

        private String intLocNoInd;

        public SiteId(String intlLocNo1, String intLocNo2, String intLocNoInd) {
            this.intlLocNo1 = intlLocNo1;
            this.intLocNo2 = intLocNo2;
            this.intLocNoInd = intLocNoInd;
        }

        public String getIntlLocNo1() {
            return intlLocNo1;
        }

        public String getIntLocNo2() {
            return intLocNo2;
        }

        public String getIntLocNoInd() {
            return intLocNoInd;
        }
    }

    private static <T> List<T> asNoNullsList(T... elements) {
        if (elements == null) {
            return null;
        }

        List<T> list = stream(elements).filter(Objects::nonNull).collect(Collectors.toList());

        return list.size() != 0 ? list : null;
    }

}
