package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class OperationalTimesSchedule {

	@JsonSerialize(using = CustomInstantIsoSerializer.class)
	@JsonDeserialize(using = CustomInstantIsoDeserializer.class)
	private Instant lastUpdated;

	private WeeklySchedule base;

	private List<WeeklyScheduleException> exceptions;

	public WeeklySchedule getBase() {
		return base;
	}

	public OperationalTimesSchedule() {
	}

	public OperationalTimesSchedule(final Instant lastUpdated, final WeeklySchedule base, final List<WeeklyScheduleException> exceptions) {
		this.lastUpdated = lastUpdated;
		this.base = base;
		this.exceptions = exceptions;
	}

	public Instant getLastUpdated() {
		return lastUpdated;
	}

	public void setLastUpdated(final Instant lastUpdated) {
		this.lastUpdated = lastUpdated;
	}

	public void setBase(final WeeklySchedule base) {
		this.base = base;
	}

	public List<WeeklyScheduleException> getExceptions() {
		return exceptions;
	}

	public void setExceptions(final List<WeeklyScheduleException> exceptions) {
		this.exceptions = exceptions;
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final OperationalTimesSchedule that = (OperationalTimesSchedule) o;

		return new EqualsBuilder()
				.append(lastUpdated, that.lastUpdated)
				.append(base, that.base)
				.append(exceptions, that.exceptions)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(lastUpdated)
				.append(base)
				.append(exceptions)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("lastUpdated", lastUpdated)
				.append("base", base)
				.append("exceptions", exceptions)
				.toString();
	}
}
