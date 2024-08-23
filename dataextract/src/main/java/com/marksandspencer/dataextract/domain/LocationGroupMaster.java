package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.dataextract.domain.group.enums.ParentGroupID;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "#{@applicationConfig.getLocationGroupMasterCollectionName()}")
public class LocationGroupMaster {

    @JsonProperty
    @Id
    @Field(value = "_id")
    private String locationGroupId;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private ParentGroupID parentGroupId;

    @JsonProperty
    private String groupName;

    public String getLocationGroupId() {
        return locationGroupId;
    }

    public void setLocationGroupId(String locationGroupId) {
        this.locationGroupId = locationGroupId;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public ParentGroupID getParentGroupId() {
        return parentGroupId;
    }

    public void setParentGroupId(ParentGroupID parentGroupId) {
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

        LocationGroupMaster that = (LocationGroupMaster) o;

        return new EqualsBuilder()
                .append(locationGroupId, that.locationGroupId)
                .append(messageId, that.messageId)
                .append(parentGroupId, that.parentGroupId)
                .append(groupName, that.groupName)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locationGroupId)
                .append(messageId)
                .append(parentGroupId)
                .append(groupName)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("locationGroupId", locationGroupId)
                .append("messageId", messageId)
                .append("parentGroupId", parentGroupId)
                .append("groupName", groupName)
                .toString();
    }
}
