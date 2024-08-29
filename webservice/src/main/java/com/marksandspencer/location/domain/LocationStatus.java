package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

/**
 * Part of the Location object.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "blockingReason",
        "blockFromDate",
        "blockToDate"
        })
@Document(collection = "LocationStatus")
public class LocationStatus {

    @JsonProperty
    @Schema(description = "Mapping I005/Site/Layout/BlockingReason map to enum list")
    private String blockingReason;

    @JsonProperty
    @Schema(description = "Just a date. Values only valid when the Location Status is Temporary Closure. Mapping I005/Site/Layout/BlockFromDate")
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant blockFromDate;

    @JsonProperty
    @Schema(description = "Just a date. Values only valid when the Location Status is Temporary Closure. Mapping I005/Site/Layout/BlockToDate")
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant blockToDate;

    public String getBlockingReason() {
        return blockingReason;
    }

    public void setBlockingReason(final String blockingReason) {
        this.blockingReason = blockingReason;
    }

    public Instant getBlockFromDate() {
        return blockFromDate;
    }

    public void setBlockFromDate(final Instant blockFromDate) {
        this.blockFromDate = blockFromDate;
    }

    public Instant getBlockToDate() {
        return blockToDate;
    }

    public void setBlockToDate(final Instant blockToDate) {
        this.blockToDate = blockToDate;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final LocationStatus that = (LocationStatus) o;

        return new EqualsBuilder()
                .append(blockingReason, that.blockingReason)
                .append(blockFromDate, that.blockFromDate)
                .append(blockToDate, that.blockToDate)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(blockingReason)
                .append(blockFromDate)
                .append(blockToDate)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "LocationStatus{"
                + "blockingReason='" + blockingReason + '\''
                + ", blockFromDate='" + blockFromDate + '\''
                + ", blockToDate='" + blockToDate + '\''
                + '}';
    }
}