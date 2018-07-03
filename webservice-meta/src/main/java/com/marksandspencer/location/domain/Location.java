package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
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
@Document(collection = "#{applicationConfig.getCollectionName()}")
public class Location {

	/**
	 * Please note the attributes below are currently not comprehensive of
	 * the entire location object.
	 */

	@JsonProperty
	@Id
	@Field(value = "_id")
	private String locationId;

	@JsonProperty
	@LastModifiedDate
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	@Indexed
	private Instant lastUpdated;

	@JsonProperty
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	private Instant lastUpdatedSource;

	public String getLocationId() {
		return locationId;
	}

	public void setLocationId(String locationId) {
		this.locationId = locationId;
	}

	public Instant getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(Instant lastUpdated) {
		this.lastUpdated = lastUpdated;
	}

	public Instant getLastUpdatedSource() {
		return lastUpdatedSource;
	}

	public void setLastUpdatedSource(Instant lastUpdatedSource) {
		this.lastUpdatedSource = lastUpdatedSource;
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) return true;

		if (o == null || getClass() != o.getClass()) return false;

		Location location = (Location) o;

		return new EqualsBuilder()
				.append(locationId, location.locationId)
				.append(lastUpdated, location.lastUpdated)
				.append(lastUpdatedSource, location.lastUpdatedSource)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(locationId)
				.append(lastUpdated)
				.append(lastUpdatedSource)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("locationId", locationId)
				.append("lastUpdated", lastUpdated)
				.append("lastUpdatedSource", lastUpdatedSource)
				.toString();
	}
}
