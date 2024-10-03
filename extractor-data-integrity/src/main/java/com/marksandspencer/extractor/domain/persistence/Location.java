package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

/**
 * This class holds the full details of the location objects.
 */
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
/*
 The @Field annotations are the field names in the Mongo database we want to interact with.
 */
// This is the annotation for MongoDB
@Document(collection = "#{@applicationConfig.getLocationCollectionName()}")
public class Location {

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String offset;

    @JsonProperty
    @LastModifiedDate
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String locationId;

    @JsonProperty
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty
    private String sapSiteCode;

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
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

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public String getSapSiteCode() {
        return sapSiteCode;
    }

    public void setSapSiteCode(String sapSiteCode) {
        this.sapSiteCode = sapSiteCode;
    }

    @Override
    public String toString() {
        return "Location{"
                + "messageId='" + messageId + '\''
                + ", offset='" + offset + '\''
                + ", sapSiteCode='" + sapSiteCode + '\''
                + ", lastUpdated=" + lastUpdated
                + ", locationId='" + locationId + '\''
                + ", lastUpdatedSource=" + lastUpdatedSource
                + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Location location = (Location) o;

        if (!messageId.equals(location.messageId)) {
            return false;
        }
        if (!offset.equals(location.offset)) {
            return false;
        }
        if (!lastUpdated.equals(location.lastUpdated)) {
            return false;
        }
        if (!locationId.equals(location.locationId)) {
            return false;
        }
        if (!lastUpdatedSource.equals(location.lastUpdatedSource)) {
            return false;
        }
        return sapSiteCode != null ? sapSiteCode.equals(location.sapSiteCode) : location.sapSiteCode == null;
    }

    @Override
    public int hashCode() {
        int result = messageId.hashCode();
        result = 31 * result + offset.hashCode();
        result = 31 * result + lastUpdated.hashCode();
        result = 31 * result + locationId.hashCode();
        result = 31 * result + lastUpdatedSource.hashCode();
        result = 31 * result + (sapSiteCode != null ? sapSiteCode.hashCode() : 0);
        return result;
    }
}
