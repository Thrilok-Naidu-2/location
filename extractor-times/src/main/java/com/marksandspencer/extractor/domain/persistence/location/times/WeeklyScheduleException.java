package com.marksandspencer.extractor.domain.persistence.location.times;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.time.LocalDate;

public class WeeklyScheduleException {

	private LocalDate validFrom;

	private LocalDate validTo;

	private WeeklySchedule exceptionSchedule;

	public WeeklyScheduleException(final LocalDate validFrom) {
		this.validFrom = validFrom;
	}

	public WeeklyScheduleException(final LocalDate validFrom, final LocalDate validTo, final WeeklySchedule exceptionSchedule) {
		this.validFrom = validFrom;
		this.validTo = validTo;
		this.exceptionSchedule = exceptionSchedule;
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

	public WeeklySchedule getExceptionSchedule() {
		return exceptionSchedule;
	}

	public void setExceptionSchedule(final WeeklySchedule exceptionSchedule) {
		this.exceptionSchedule = exceptionSchedule;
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
				.append(exceptionSchedule, that.exceptionSchedule)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(validFrom)
				.append(validTo)
				.append(exceptionSchedule)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("validFrom", validFrom)
				.append("validTo", validTo)
				.append("exceptionSchedule", exceptionSchedule)
				.toString();
	}
}
