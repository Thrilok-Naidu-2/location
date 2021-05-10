package com.marksandspencer.extractor.domain.kafka;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import com.marksandspencer.extractor.domain.ParentGroup;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


import java.time.Instant;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
public class GlnLocationGroups {

    @JsonProperty("_id")
    private String id;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    @JsonProperty
    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdated;

    @JsonProperty
    private String messageId;

    @JsonProperty
    private List<String> offsets;

    @JsonProperty
    private String idocNumber;

    @JsonProperty
    private List<ParentGroup> parentGroups;



    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public List<String> getOffsets() {
        return offsets;
    }

    public void setOffsets(final List<String> offsets) {
        this.offsets = offsets;
    }

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(final String idocNumber) {
        this.idocNumber = idocNumber;
    }

    public List<ParentGroup> getParentGroups() {
        return parentGroups;
    }

    public void setParentGroups(List<ParentGroup> parentGroups) {
        this.parentGroups = parentGroups;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        GlnLocationGroups that = (GlnLocationGroups) o;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(lastUpdatedSource, that.lastUpdatedSource)
                .append(messageId, that.messageId)
                .append(parentGroups, that.parentGroups)
                .append(idocNumber, that.idocNumber)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(lastUpdatedSource)
                .append(messageId)
                .append(parentGroups)
                .append(idocNumber)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("id", id)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("lastUpdated", lastUpdated)
                .append("messageId", messageId)
                .append("offset", offsets)
                .append("idocNumber", idocNumber)
                .append("parentGroups", parentGroups)
                .toString();
    }
}
