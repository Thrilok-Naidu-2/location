package com.marksandspencer.extractor.domain.persistence;


import org.springframework.data.mongodb.core.mapping.Document;


@Document(collection = "LocationStatus")
public class LocationStatus {

    private String blockingReason;

    private String blockFromDate;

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