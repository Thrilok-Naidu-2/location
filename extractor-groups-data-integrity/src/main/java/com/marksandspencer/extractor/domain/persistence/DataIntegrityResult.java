package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document(collection = "#{@applicationConfig.getLocationGroupsIntegrityCollectionName()}")
@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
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
    private String messageId;

    @JsonProperty
    private String messageType;

    @JsonProperty
    private String idocType;

    @JsonProperty
    private int idocCount;

    @JsonProperty
    private int siteCount;

    @JsonProperty
    private int classCount;

    @JsonProperty
    private String sapManifestError;

    @JsonProperty
    private List<String> missingIDOCsInES;

    @JsonProperty
    private List<String> missingSiteIdsInES;

    @JsonProperty
    private List<String> missingGroupNameDescriptionInES;

    @JsonProperty
    private List<String> otherMinorMismatch;

    @JsonProperty
    private List<String> missingLocationGroupEvents;

    @JsonProperty
    private String offset;

    public Instant getStartTime() {
        return startTime;
    }

    public void setStartTime(Instant startTime) {
        this.startTime = startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public void setEndTime(Instant endTime) {
        this.endTime = endTime;
    }

    public String getSourceTransactionId() {
        return sourceTransactionId;
    }

    public void setSourceTransactionId(String sourceTransactionId) {
        this.sourceTransactionId = sourceTransactionId;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getIdocType() {
        return idocType;
    }

    public void setIdocType(String idocType) {
        this.idocType = idocType;
    }

    public int getIdocCount() {
        return idocCount;
    }

    public void setIdocCount(int idocCount) {
        this.idocCount = idocCount;
    }

    public int getSiteCount() {
        return siteCount;
    }

    public void setSiteCount(int siteCount) {
        this.siteCount = siteCount;
    }

    public int getClassCount() {
        return classCount;
    }

    public void setClassCount(int classCount) {
        this.classCount = classCount;
    }

    public String getSapManifestError() {
        return sapManifestError;
    }

    public void setSapManifestError(String sapManifestError) {
        this.sapManifestError = sapManifestError;
    }

    public List<String> getMissingIDOCsInES() {
        return missingIDOCsInES;
    }

    public void setMissingIDOCsInES(List<String> missingIDOCsInES) {
        this.missingIDOCsInES = missingIDOCsInES;
    }

    public List<String> getMissingSiteIdsInES() {
        return missingSiteIdsInES;
    }

    public void setMissingSiteIdsInES(List<String> missingSiteIdsInES) {
        this.missingSiteIdsInES = missingSiteIdsInES;
    }

    public List<String> getMissingGroupNameDescriptionInES() {
        return missingGroupNameDescriptionInES;
    }

    public void setMissingGroupNameDescriptionInES(List<String> missingGroupNameDescriptionInES) {
        this.missingGroupNameDescriptionInES = missingGroupNameDescriptionInES;
    }

    public List<String> getOtherMinorMismatch() {
        return otherMinorMismatch;
    }

    public void setOtherMinorMismatch(List<String> otherMinorMismatch) {
        this.otherMinorMismatch = otherMinorMismatch;
    }

    public List<String> getMissingLocationGroupEvents() {
        return missingLocationGroupEvents;
    }

    public void setMissingLocationGroupEvents(List<String> missingLocationGroupEvents) {
        this.missingLocationGroupEvents = missingLocationGroupEvents;
    }

    public String getOffset() {
        return offset;
    }

    public void setOffset(String offset) {
        this.offset = offset;
    }

    @Override
    public String toString() {
        return "DataIntegrityResult{"
                + "startTime=" + startTime
                + ", endTime=" + endTime
                + ", sourceTransactionId='" + sourceTransactionId + '\''
                + ", messageId='" + messageId + '\''
                + ", messageType='" + messageType + '\''
                + ", idocType='" + idocType + '\''
                + ", idocCount=" + idocCount
                + ", siteCount=" + siteCount
                + ", classCount=" + classCount
                + ", sapManifestError='" + sapManifestError + '\''
                + ", missingIDOCsInES=" + missingIDOCsInES
                + ", missingSiteIdsInES=" + missingSiteIdsInES
                + ", missingGroupNameDescriptionInES=" + missingGroupNameDescriptionInES
                + ", otherMinorMismatch=" + otherMinorMismatch
                + ", missingLocationGroupEvents=" + missingLocationGroupEvents
                + ", offset=" + offset
                + '}';
    }
}
