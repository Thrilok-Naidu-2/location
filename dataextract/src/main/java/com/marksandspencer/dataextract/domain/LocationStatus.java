package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "blockingReason",
        "blockFromDate",
        "blockToDate"
        })
@XmlType(propOrder = {
        "blockingReason",
        "blockFromDate",
        "blockToDate"
        })
@XmlRootElement(name = "locationStatus")
@Document(collection = "LocationStatus")
public class LocationStatus {

    @JsonProperty
    private String blockingReason;

    @JsonProperty
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    private LocalDate blockFromDate;

    @JsonProperty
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
        return new ToStringBuilder(this)
                .append("blockingReason", blockingReason)
                .append("blockFromDate", blockFromDate)
                .append("blockToDate", blockToDate)
                .toString();
    }
}