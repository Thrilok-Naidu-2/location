package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "#{@applicationConfig.getCollectionName()}")
public class DataIntegrityResult {

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant startTime;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant endTime;

    @JsonProperty
    @Id
    private String sourceTransactionId;

    @JsonProperty
    private String offset;

    @JsonProperty
    private long locationCountInMongo;

    @JsonProperty
    private long locationCountInSap;

    @JsonProperty
    private long sapSiteCountInMongo;

    @JsonProperty
    private long sapSiteCountInSap;

    @JsonProperty
    private List<String> additionalLocationsInSap;

    @JsonProperty
    private List<String> additionalLocationsInMongo;

    @JsonProperty
    private List<String> additionalSapSiteCountInSap;

    @JsonProperty
    private List<String> additionalSapSiteCountInMongo;

    @JsonProperty
    @Indexed(name = "lastUpdated_1")
    @JsonSerialize(using = CustomLocalDateIsoSerializer.class)
    @JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @LastModifiedDate
    @Indexed(name = "lastUpdatedSource_1")
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(final String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(final Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(final Instant endTime) {
        this.endTime = endTime;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(final Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public long getLocationCountInMongo() {
        return locationCountInMongo;
    }

    public void setLocationCountInMongo(long locationCountInMongo) {
        this.locationCountInMongo = locationCountInMongo;
    }

    public long getLocationCountInSap() {
        return locationCountInSap;
    }

    public void setLocationCountInSap(long locationCountInSap) {
        this.locationCountInSap = locationCountInSap;
    }

    public long getSapSiteCountInMongo() {
        return sapSiteCountInMongo;
    }

    public void setSapSiteCountInMongo(long sapSiteCountInMongo) {
        this.sapSiteCountInMongo = sapSiteCountInMongo;
    }

    public long getSapSiteCountInSap() {
        return sapSiteCountInSap;
    }

    public void setSapSiteCountInSap(long sapSiteCountInSap) {
        this.sapSiteCountInSap = sapSiteCountInSap;
    }

    public List<String> getAdditionalLocationsInSap() {
        return additionalLocationsInSap;
    }

    public void setAdditionalLocationsInSap(List<String> additionalLocationsInSap) {
        this.additionalLocationsInSap = additionalLocationsInSap;
    }

    public List<String> getAdditionalLocationsInMongo() {
        return additionalLocationsInMongo;
    }

    public void setAdditionalLocationsInMongo(List<String> additionalLocationsInMongo) {
        this.additionalLocationsInMongo = additionalLocationsInMongo;
    }

    public List<String> getAdditionalSapSiteCountInSap() {
        return additionalSapSiteCountInSap;
    }

    public void setAdditionalSapSiteCountInSap(List<String> additionalSapSiteCountInSap) {
        this.additionalSapSiteCountInSap = additionalSapSiteCountInSap;
    }

    public List<String> getAdditionalSapSiteCountInMongo() {
        return additionalSapSiteCountInMongo;
    }

    public void setAdditionalSapSiteCountInMongo(List<String> additionalSapSiteCountInMongo) {
        this.additionalSapSiteCountInMongo = additionalSapSiteCountInMongo;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("startTime", startTime)
                .append("endTime", endTime)
                .append("sourceTransactionId", sourceTransactionId)
                .append("offset", offset)
                .append("locationCountInMongo", locationCountInMongo)
                .append("locationCountInSap", locationCountInSap)
                .append("sapSiteCountInMongo", sapSiteCountInMongo)
                .append("sapSiteCountInSap", sapSiteCountInSap)
                .append("additionalLocationsInSap", additionalLocationsInSap)
                .append("additionalLocationsInMongo", additionalLocationsInMongo)
                .append("additionalSapSiteCountInSap", additionalSapSiteCountInSap)
                .append("additionalSapSiteCountInMongo", additionalSapSiteCountInMongo)
                .append("lastUpdated", lastUpdated)
                .append("lastUpdatedSource", lastUpdatedSource)
                .toString();
    }
}
