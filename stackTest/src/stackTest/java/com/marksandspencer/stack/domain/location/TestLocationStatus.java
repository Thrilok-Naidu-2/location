package com.marksandspencer.stack.domain.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class TestLocationStatus {

    @JsonProperty
    private String blockingReason;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate blockFromDate;

    @JsonProperty
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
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