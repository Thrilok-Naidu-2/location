package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "#{@applicationConfig.getLocationGroupsReconciliationCollectionName()}")
public class LocationGroupsReconciliation {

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
	private String offSet;

	@JsonProperty
	private String messageType;

	@JsonProperty
	private String iDocType;

	@JsonProperty
	private int countOfSplitMessages;

	@JsonProperty
	private List<String> siteId;

	@JsonProperty
	private Instant createdTimeStamp;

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

	public String getOffSet() {
		return offSet;
	}

	public void setOffSet(final String offSet) {
		this.offSet = offSet;
	}

	public String getMessageType() {
		return messageType;
	}

	public void setMessageType(final String messageType) {
		this.messageType = messageType;
	}

	public String getiDocType() {
		return iDocType;
	}

	public void setiDocType(final String iDocType) {
		this.iDocType = iDocType;
	}

	public Instant getCreatedTimeStamp() {
		return createdTimeStamp;
	}

	public void setCreatedTimeStamp(final Instant createdTimeStamp) {
		this.createdTimeStamp = createdTimeStamp;
	}

	public int getCountOfSplitMessages() {
		return countOfSplitMessages;
	}

	public void setCountOfSplitMessages(final int countOfSplitMessages) {
		this.countOfSplitMessages = countOfSplitMessages;
	}

	public List<String> getSiteId() {
		return siteId;
	}

	public void setSiteId(final List<String> siteId) {
		this.siteId = siteId;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof LocationGroupsReconciliation)) {
			return false;
		}
		final LocationGroupsReconciliation that = (LocationGroupsReconciliation) o;
		return Objects.equals(getId(), that.getId())
				&& Objects.equals(getMessageId(), that.getMessageId())
				&& Objects.equals(getTopicName(), that.getTopicName())
				&& Objects.equals(getOffSet(), that.getOffSet())
				&& Objects.equals(getMessageType(), that.getMessageType())
				&& Objects.equals(getiDocType(), that.getiDocType())
				&& Objects.equals(getCreatedTimeStamp(), that.getCreatedTimeStamp());
	}

	@Override
	public int hashCode() {
		return Objects.hash(getId(), getMessageId(), getTopicName(), getOffSet(), getMessageType(), getiDocType(), getCreatedTimeStamp());
	}

	@Override
	public String toString() {
		return "LocationGroupsReconciliation{"
				+ "id='" + id + '\''
				+ ", messageId='" + messageId + '\''
				+ ", topicName='" + topicName + '\''
				+ ", offSet='" + offSet + '\''
				+ ", messageType='" + messageType + '\''
				+ ", iDocType='" + iDocType + '\''
				+ ", createdTimeStamp=" + createdTimeStamp
				+ '}';
	}
}
