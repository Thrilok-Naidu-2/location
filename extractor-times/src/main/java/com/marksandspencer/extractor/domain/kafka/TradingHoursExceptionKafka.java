package com.marksandspencer.extractor.domain.kafka;

import com.thoughtworks.xstream.annotations.XStreamAlias;

public class TradingHoursExceptionKafka {

    @XStreamAlias("ValidFromDate")
    private String validFromDate;

    @XStreamAlias("ValidToDate")
    private String validToDate;

    @XStreamAlias("Validity")
    private Validity validity;

    public TradingHoursExceptionKafka() {
    }

    public TradingHoursExceptionKafka(final String validFromDate, final String validToDate, final Validity validity) {
        this.validFromDate = validFromDate;
        this.validToDate = validToDate;
        this.validity = validity;
    }

    public String getValidFromDate() {
        return validFromDate;
    }

    public void setValidFromDate(final String validFromDate) {
        this.validFromDate = validFromDate;
    }

    public String getValidToDate() {
        return validToDate;
    }

    public void setValidToDate(final String validToDate) {
        this.validToDate = validToDate;
    }

    public Validity getValidity() {
        return validity;
    }

    public void setValidity(final Validity validity) {
        this.validity = validity;
    }
}
