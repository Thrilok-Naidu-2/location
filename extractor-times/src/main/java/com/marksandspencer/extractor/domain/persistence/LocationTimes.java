package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.validation.constraints.Size;
import java.time.Instant;

@Document(collection = "#{applicationConfig.getLocationTimesCollection()}")
public class LocationTimes {

	@Id
	@Size(min = 13, max = 13)
	private String locationId;

	@JsonInclude(JsonInclude.Include.NON_NULL)
	private OperationalTimesSchedule tradingHours;

	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant lastUpdated;

	public LocationTimes() {
	}

	public LocationTimes(final String locationId, final OperationalTimesSchedule tradingHours, final Instant lastUpdated) {
		this.locationId = locationId;
		this.tradingHours = tradingHours;
		this.lastUpdated = lastUpdated;
	}

	public String getLocationId() {
		return locationId;
	}

	public void setLocationId(final String locationId) {
		this.locationId = locationId;
	}

	public OperationalTimesSchedule getTradingHours() {
		return tradingHours;
	}

	public void setTradingHours(final OperationalTimesSchedule tradingHours) {
		this.tradingHours = tradingHours;
	}

	public Instant getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(final Instant lastUpdated) {
		this.lastUpdated = lastUpdated;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final LocationTimes that = (LocationTimes) o;

		return new EqualsBuilder()
				.append(locationId, that.locationId)
				.append(tradingHours, that.tradingHours)
				.append(lastUpdated, that.lastUpdated)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(locationId)
				.append(tradingHours)
				.append(lastUpdated)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("locationId", locationId)
				.append("tradingHours", tradingHours)
				.append("lastUpdated", lastUpdated)
				.toString();
	}
}
