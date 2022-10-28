package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Document(collection = "#{@applicationConfig.getFilteredLocationEventsCollectionName()}")

public class FilteredLocationEvents {

    @Id
    @Indexed(name = "sapSiteCode_index", background = true)
    private String sapSiteCode;

    @JsonProperty
    private String filteredReason;

    @LastModifiedDate
    private Instant lastUpdated;

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    public String getFilteredReason() {
        return this.filteredReason;
    }

    public void setFilteredReason(String filteredReason) {
        this.filteredReason = filteredReason;
    }

    @Override
    public String toString() {
        return "FilteredLocation{"
                + "sapSiteCode='" + sapSiteCode + '\''
                + "filteredReason" + filteredReason + '\''
                + "lastUpdated" + lastUpdated + '\''
                + '}';
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(sapSiteCode)
                .append(filteredReason)
                .append(lastUpdated)
                .toHashCode();
    }
}
