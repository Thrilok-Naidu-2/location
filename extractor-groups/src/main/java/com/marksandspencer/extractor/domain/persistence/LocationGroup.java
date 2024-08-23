package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.common.ParentGroupType;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "#{@applicationConfig.getLocationGroupMastercollectionName()}")
public class LocationGroup {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String locationGroupId;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty
    @LastModifiedDate
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private String offset;

    @JsonProperty
    private String idocNumber;

    @JsonProperty
    private ParentGroupType parentGroupId;

    @JsonProperty
    private String groupName;

    public String getLocationGroupId() {
        return locationGroupId;
    }

    public void setLocationGroupId(String locationGroupId) {
        this.locationGroupId = locationGroupId;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(final String offset) {
        this.offset = offset;
    }

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(final String idocNumber) {
        this.idocNumber = idocNumber;
    }

    public ParentGroupType getParentGroupId() {
        return parentGroupId;
    }

    public void setParentGroupId(ParentGroupType parentGroupId) {
        this.parentGroupId = parentGroupId;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        LocationGroup that = (LocationGroup) o;

        return new EqualsBuilder()
                .append(locationGroupId, that.locationGroupId)
                .append(lastUpdatedSource, that.lastUpdatedSource)
                .append(messageId, that.messageId)
                .append(parentGroupId, that.parentGroupId)
                .append(groupName, that.groupName)
                .append(idocNumber, this.idocNumber)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locationGroupId)
                .append(lastUpdatedSource)
                .append(messageId)
                .append(parentGroupId)
                .append(groupName)
                .append(idocNumber)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("locationGroupId", locationGroupId)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("lastUpdated", lastUpdated)
                .append("messageId", messageId)
                .append("offset", offset)
                .append("parentGroupId", parentGroupId)
                .append("groupName", groupName)
                .append("idocNumber", idocNumber)
                .toString();
    }
}
