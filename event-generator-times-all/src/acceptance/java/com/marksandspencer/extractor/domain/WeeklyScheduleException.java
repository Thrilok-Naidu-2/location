package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.helper.CustomEpochMilliLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomLocalDateIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDate;

public class WeeklyScheduleException {

	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	private LocalDate validFrom;

	@JsonDeserialize(using = CustomLocalDateIsoDeserializer.class)
	@JsonSerialize(using = CustomLocalDateIsoSerializer.class)
	private LocalDate validTo;

	@JsonInclude(JsonInclude.Include.NON_NULL)
	private WeeklyScheduleForException exception;

	public WeeklyScheduleException() {
	}

	public WeeklyScheduleException(final LocalDate validFrom, final LocalDate validTo, final WeeklyScheduleForException exception) {
		this.validFrom = validFrom;
		this.validTo = validTo;
		setException(exception);
	}

	public LocalDate getValidFrom() {
		return validFrom;
	}

	public void setValidFrom(final LocalDate validFrom) {
		this.validFrom = validFrom;
	}

	public LocalDate getValidTo() {
		return validTo;
	}

	public void setValidTo(final LocalDate validTo) {
		this.validTo = validTo;
	}

	public WeeklyScheduleForException getException() {
		return exception;
	}

	public void setException(final WeeklyScheduleForException exception) {
		this.exception = isAnyDaySet(exception) ? exception : null;
	}

	private static boolean isAnyDaySet(final WeeklyScheduleForException exception) {
		return exception != null && (exception.getSunday() != null || exception.getMonday() != null || exception.getTuesday() != null || exception.getWednesday() != null || exception.getThursday() != null || exception.getFriday() != null || exception.getSaturday() != null);
	}

	@Override
	public boolean equals(final Object o) {
		if (this == o) {
			return true;
		}

		if (o == null || getClass() != o.getClass()) {
			return false;
		}

		final WeeklyScheduleException that = (WeeklyScheduleException) o;

		return new EqualsBuilder()
				.append(validFrom, that.validFrom)
				.append(validTo, that.validTo)
				.append(exception, that.exception)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(validFrom)
				.append(validTo)
				.append(exception)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("validFrom", validFrom)
				.append("validTo", validTo)
				.append("exception", exception)
				.toString();
	}
}
