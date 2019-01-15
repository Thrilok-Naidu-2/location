package com.marksandspencer.dataextract.domain.location.times;

import org.junit.jupiter.api.Test;

import static java.time.LocalTime.now;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class WeeklyScheduleExceptionTest {

	@Test
	public void weeklyScheduleIsSetToNullIfNull_constructor() {

		WeeklyScheduleForException setWeeklySchedule = getWeeklyScheduleAfterSetViaConstructor(null);

		assertNull(setWeeklySchedule);
	}

	@Test
	public void weeklyScheduleIsSetToNullIfNull_setter() {

		WeeklyScheduleForException setWeeklySchedule = getWeeklyScheduleAfterSetViaSetter(null);

		assertNull(setWeeklySchedule);
	}

	@Test
	public void weeklyScheduleIsSetToNullIfNoDaySet_constructor() {

		WeeklyScheduleForException weeklySchedule = new WeeklyScheduleForException(null, null, null, null, null, null, null);

		WeeklyScheduleForException setWeeklySchedule = getWeeklyScheduleAfterSetViaConstructor(weeklySchedule);

		assertNull(setWeeklySchedule);
	}

	@Test
	public void weeklyScheduleIsSetToNullIfNoDaySet_setter() {
		WeeklyScheduleForException weeklySchedule = new WeeklyScheduleForException(null, null, null, null, null, null, null);

		WeeklyScheduleForException setWeeklySchedule = getWeeklyScheduleAfterSetViaSetter(weeklySchedule);

		assertNull(setWeeklySchedule);
	}

	@Test
	public void weeklyScheduleIsNotSetToNullIfAnyDaySet_constructor() {
		ScheduleTimes scheduleTimes = new ScheduleTimes(now(), now());

		weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForException(scheduleTimes, null, null, null, null, null, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForException(null, scheduleTimes, null, null, null, null, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForException(null, null, scheduleTimes, null, null, null, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForException(null, null, null, scheduleTimes, null, null, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForException(null, null, null, null, scheduleTimes, null, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForException(null, null, null, null, null, scheduleTimes, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(new WeeklyScheduleForException(null, null, null, null, null, null, scheduleTimes));
	}

	@Test
	public void weeklyScheduleIsNotSetToNullIfAnyDaySet_setter() {
		ScheduleTimes scheduleTimes = new ScheduleTimes(now(), now());

		weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForException(scheduleTimes, null, null, null, null, null, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForException(null, scheduleTimes, null, null, null, null, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForException(null, null, scheduleTimes, null, null, null, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForException(null, null, null, scheduleTimes, null, null, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForException(null, null, null, null, scheduleTimes, null, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForException(null, null, null, null, null, scheduleTimes, null));
		weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(new WeeklyScheduleForException(null, null, null, null, null, null, scheduleTimes));
	}

	private void weeklyScheduleIsNotSetToNullIfAnyDaySetViaConstructor(WeeklyScheduleForException weeklySchedule) {
		WeeklyScheduleForException setWeeklySchedule = getWeeklyScheduleAfterSetViaConstructor(weeklySchedule);
		assertNotNull(setWeeklySchedule);
	}

	private WeeklyScheduleForException getWeeklyScheduleAfterSetViaConstructor(WeeklyScheduleForException weeklySchedule) {

		WeeklyScheduleException weeklyScheduleException = new WeeklyScheduleException(null, null, weeklySchedule);

		return weeklyScheduleException.getException();
	}

	private void weeklyScheduleIsNotSetToNullIfAnyDaySetViaSetter(WeeklyScheduleForException weeklySchedule) {
		WeeklyScheduleForException setWeeklySchedule = getWeeklyScheduleAfterSetViaSetter(weeklySchedule);
		assertNotNull(setWeeklySchedule);
	}

	private WeeklyScheduleForException getWeeklyScheduleAfterSetViaSetter(WeeklyScheduleForException weeklySchedule) {

		WeeklyScheduleException weeklyScheduleException = new WeeklyScheduleException();

		weeklyScheduleException.setException(weeklySchedule);

		return weeklyScheduleException.getException();
	}

}