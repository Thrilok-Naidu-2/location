package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "LocationStatus")
public class LocationStatus {

    private String blockingReason;

    private LocalDate blockFromDate;

    private LocalDate blockToDate;

    public String getBlockingReason() {
        return blockingReason;
    }

    public void setBlockingReason(final String blockingReason) {
        this.blockingReason = blockingReason;
    }

    public LocalDate getBlockFromDate() {
        return blockFromDate;
    }

    public void setBlockFromDate(final LocalDate blockFromDate) {
        this.blockFromDate = blockFromDate;
    }

    public LocalDate getBlockToDate() {
        return blockToDate;
    }

    public void setBlockToDate(final LocalDate blockToDate) {
        this.blockToDate = blockToDate;
    }

}