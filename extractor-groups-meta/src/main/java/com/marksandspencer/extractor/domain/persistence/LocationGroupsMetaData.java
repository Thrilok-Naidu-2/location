package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.google.gson.annotations.SerializedName;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "#{@applicationConfig.getLocationGroupsMetaDataCollectionName()}")
public class LocationGroupsMetaData {

    @JsonProperty
    @Id
    @Field(value = "_id")
    @SerializedName("_id")
    private String id;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String topicName;

    @JsonProperty
    private List<String> offSet;

    @JsonProperty
    private String messageType;

    @JsonProperty
    private String idocType;

    @JsonProperty
    private List<String> siteId;

    @JsonProperty
    private List<String> groupNameDescription;

    @JsonProperty
    private Instant createdTimeStamp;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    public String getId() {
        return id;
    }

    public void setId(final String id) {
        this.id = id;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(final String messageId) {
        this.messageId = messageId;
    }

    public String getTopicName() {
        return topicName;
    }

    public void setTopicName(final String topicName) {
        this.topicName = topicName;
    }

    public List<String> getOffSet() {
        return offSet;
    }

    public void setOffSet(final List<String> offSet) {
        this.offSet = offSet;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(final String messageType) {
        this.messageType = messageType;
    }

    public String getiDocType() {
        return idocType;
    }

    public void setiDocType(final String idocType) {
        this.idocType = idocType;
    }

    public List<String> getSiteId() {
        return siteId;
    }

    public void setSiteId(final List<String> siteId) {
        this.siteId = siteId;
    }

    public List<String> getGroupNameDescription() {
        return groupNameDescription;
    }

    public void setGroupNameDescription(final List<String> groupNameDescription) {
        this.groupNameDescription = groupNameDescription;
    }

    public Instant getCreatedTimeStamp() {
        return createdTimeStamp;
    }

    public void setCreatedTimeStamp(final Instant createdTimeStamp) {
        this.createdTimeStamp = createdTimeStamp;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(final Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LocationGroupsMetaData)) {
            return false;
        }
        final LocationGroupsMetaData that = (LocationGroupsMetaData) o;
        return Objects.equals(getId(), that.getId())
                && Objects.equals(getMessageId(), that.getMessageId())
                && Objects.equals(getTopicName(), that.getTopicName())
                && Objects.equals(getOffSet(), that.getOffSet())
                && Objects.equals(getMessageType(), that.getMessageType())
                && Objects.equals(getiDocType(), that.getiDocType())
                && Objects.equals(getSiteId(), that.getSiteId())
                && Objects.equals(getGroupNameDescription(), that.getGroupNameDescription())
                && Objects.equals(getCreatedTimeStamp(), that.getCreatedTimeStamp())
                && Objects.equals(getLastUpdatedSource(), that.getLastUpdatedSource());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getMessageId(), getTopicName(), getOffSet(), getMessageType(), getiDocType(), getSiteId(), getGroupNameDescription(), getCreatedTimeStamp(), getLastUpdatedSource());
    }

    @Override
    public String toString() {
        return "LocationGroupsMetaData{"
                + "id='" + id + '\''
                + ", messageId='" + messageId + '\''
                + ", topicName='" + topicName + '\''
                + ", offSet=" + offSet
                + ", messageType='" + messageType + '\''
                + ", iDocType='" + idocType + '\''
                + ", siteId=" + siteId
                + ", groupNameDescription=" + groupNameDescription
                + ", createdTimeStamp=" + createdTimeStamp
                + ", lastUpdatedSource=" + lastUpdatedSource
                + '}';
    }
}
