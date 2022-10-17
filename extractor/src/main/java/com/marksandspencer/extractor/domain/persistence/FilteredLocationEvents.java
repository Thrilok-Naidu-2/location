package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "#{@applicationConfig.getFilteredLocationEventsCollectionName()}")

public class FilteredLocationEvents {

    @Id
    @Indexed(name = "sapSiteCode_index", background = true)
    private String sapSiteCode;

    @JsonProperty
    private String filteredReason;



    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    public String getFilteredReason() {
        return filteredReason;
    }

    public void setFilteredReason(String filteredReason) {
        this.filteredReason = filteredReason;
    }

    @Override
    public String toString() {
        return "FilteredLocation{"
                + "sapSiteCode='" + sapSiteCode + '\''
                + "filteredReason" + filteredReason + '\''
                + '}';
    }


    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(sapSiteCode)
                .append(filteredReason)
                .toHashCode();
    }
}
