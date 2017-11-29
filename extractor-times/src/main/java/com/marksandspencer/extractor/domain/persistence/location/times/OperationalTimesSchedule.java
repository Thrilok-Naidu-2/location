package com.marksandspencer.extractor.domain.persistence.location.times;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.Collection;

public class OperationalTimesSchedule {

	private WeeklySchedule base;

	private Collection<WeeklyScheduleException> exceptions;

	public WeeklySchedule getBase() {
		return base;
	}

	public OperationalTimesSchedule() {
	}

	public OperationalTimesSchedule(final WeeklySchedule base, final Collection<WeeklyScheduleException> exceptions) {
		this.base = base;
		this.exceptions = exceptions;
	}

	public void setBase(final WeeklySchedule base) {
		this.base = base;
	}

	public Collection<WeeklyScheduleException> getExceptions() {
		return exceptions;
	}

	public void setExceptions(final Collection<WeeklyScheduleException> exceptions) {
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
				.append(base, that.base)
				.append(exceptions, that.exceptions)
				.isEquals();
	}

	@Override
	public int hashCode() {
		return new HashCodeBuilder(17, 37)
				.append(base)
				.append(exceptions)
				.toHashCode();
	}

	@Override
	public String toString() {
		return new ToStringBuilder(this)
				.append("base", base)
				.append("exceptions", exceptions)
				.toString();
	}
}
