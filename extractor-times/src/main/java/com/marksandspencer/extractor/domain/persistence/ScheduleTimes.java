package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.helper.datetime.CustomLocalTimeIsoDeserializer;
import com.marksandspencer.helper.datetime.CustomLocalTimeIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalTime;

public class ScheduleTimes {

	@JsonSerialize(using = CustomLocalTimeIsoSerializer.class)
	@JsonDeserialize(using = CustomLocalTimeIsoDeserializer.class)
	private LocalTime openingTime;

	@JsonSerialize(using = CustomLocalTimeIsoSerializer.class)
	@JsonDeserialize(using = CustomLocalTimeIsoDeserializer.class)
	private LocalTime closingTime;

	public ScheduleTimes() {
	}

	public ScheduleTimes(final LocalTime openingTime, final LocalTime closingTime) {
		this.openingTime = openingTime;
		this.closingTime = closingTime;
	}

	public LocalTime getOpeningTime() {
		return openingTime;
	}

	public void setOpeningTime(final LocalTime openingTime) {
		this.openingTime = openingTime;
	}

	public LocalTime getClosingTime() {
		return closingTime;
	}

	public void setClosingTime(final LocalTime closingTime) {
		this.closingTime = closingTime;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final ScheduleTimes that = (ScheduleTimes) o;

		return new EqualsBuilder()
				.append(openingTime, that.openingTime)
				.append(closingTime, that.closingTime)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(openingTime)
				.append(closingTime)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("openingTime", openingTime)
				.append("closingTime", closingTime)
				.toString();
	}
}
