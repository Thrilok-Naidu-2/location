package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.location.times.LocationTimes;
import com.marksandspencer.dataextract.domain.location.times.OperationalTimesSchedule;
import com.marksandspencer.dataextract.domain.location.times.WeeklySchedule;
import com.marksandspencer.dataextract.domain.location.times.WeeklyScheduleException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.base;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.exception;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.friday;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.lastUpdated;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.locationTimes;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.monday;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.saturday;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.sunday;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.thursday;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.tradingHours;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.tuesday;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.validFrom;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.validTo;
import static com.marksandspencer.dataextract.testdata.LocationTimesFactory.wednesday;
import static java.lang.String.valueOf;

@SuppressWarnings({"MultipleStringLiterals"})
public class LocationTimesTestDataFactory {

	private static final long LOCATION_ID_BASE = 1000000004396L;

	private static final OperationalTimesSchedule NO_TRADING_HOURS = null;

	private static final Instant NO_LAST_UPDATED = null;

	private static final WeeklySchedule NO_BASE = null;

	private static final WeeklyScheduleException NO_EXCEPTION = null;

	private static final String LAST_UPDATED = "2017-09-18T15:00:41Z";

	public static List<LocationTimes> createDefaultTestLocationTimes() {

		List<LocationTimes> result = new ArrayList<>();

		//No trading hours
		result.add(
				locationTimes(
						locationId(1),
						NO_TRADING_HOURS
				)
		);

		//There is trading hours but neither base nor any exception is set
		result.add(
				locationTimes(
						locationId(2),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								NO_BASE,
								NO_EXCEPTION

						)
				)
		);

		//With base, no exception
		result.add(
				locationTimes(
						locationId(3),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								base(
										sunday("06:01", "16:31"),
										monday("06:02", "16:32"),
										tuesday("06:03", "16:33"),
										wednesday("06:04", "16:34"),
										thursday("06:05", "16:35"),
										friday("06:06", "16:36"),
										saturday("06:07", "16:37")),
								NO_EXCEPTION

						)
				)
		);

		//No last updated timestamp is set, should not matter here cause we filter out from the result
		result.add(
				locationTimes(
						locationId(4),
						tradingHours(
								NO_LAST_UPDATED,
								base(
										sunday("06:01", "16:31"),
										monday("06:02", "16:32"),
										tuesday("06:03", "16:33"),
										wednesday("06:04", "16:34"),
										thursday("06:05", "16:35"),
										friday("06:06", "16:36"),
										saturday("06:07", "16:37")),
								NO_EXCEPTION

						)
				)
		);

		//With one exception
		result.add(
				locationTimes(
						locationId(5),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								base(
										sunday("06:01", "16:31"),
										monday("06:02", "16:32"),
										tuesday("06:03", "16:33"),
										wednesday("06:04", "16:34"),
										thursday("06:05", "16:35"),
										friday("06:06", "16:36"),
										saturday("06:07", "16:37")),
								exception(
										validFrom("2017-10-11"),
										validTo("2017-10-17"),
										sunday("08:01", "18:31"),
										monday("08:02", "18:32"),
										tuesday("08:03", "18:33"),
										wednesday("08:04", "18:34"),
										thursday("08:05", "18:35"),
										friday("08:06", "18:36"),
										saturday("08:07", "18:37"))
						)
				)
		);

		//With more exceptions
		result.add(
				locationTimes(
						locationId(6),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								base(
										sunday("06:01", "16:31"),
										monday("06:02", "16:32"),
										tuesday("06:03", "16:33"),
										wednesday("06:04", "16:34"),
										thursday("06:05", "16:35"),
										friday("06:06", "16:36"),
										saturday("06:07", "16:37")),
								exception(
										validFrom("2017-10-11"),
										validTo("2017-10-17"),
										sunday("08:01", "18:31"),
										monday("08:02", "18:32"),
										tuesday("08:03", "18:33"),
										wednesday("08:04", "18:34"),
										thursday("08:05", "18:35"),
										friday("08:06", "18:36"),
										saturday("08:07", "18:37")),
								exception(
										validFrom("2017-11-12"),
										validTo("2017-11-18"),
										sunday("09:01", "19:31"),
										monday("09:02", "19:32"),
										tuesday("09:03", "19:33"),
										wednesday("09:04", "19:34"),
										thursday("09:05", "19:35"),
										friday("09:06", "19:36"),
										saturday("09:07", "19:37"))
						)
				)
		);

		//Base days should be present even if none of the times are set
		result.add(
				locationTimes(
						locationId(7),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								base(
										sunday(null, null),
										monday(null, null),
										tuesday(null, null),
										wednesday(null, null),
										thursday(null, null),
										friday(null, null),
										saturday(null, null)),
								NO_EXCEPTION
						)
				)
		);

		//Presents as null value if validFrom or validTo is not set
		result.add(
				locationTimes(
						locationId(8),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								base(
										sunday("06:01", "16:31"),
										monday("06:02", "16:32"),
										tuesday("06:03", "16:33"),
										wednesday("06:04", "16:34"),
										thursday("06:05", "16:35"),
										friday("06:06", "16:36"),
										saturday("06:07", "16:37")),
								exception(
										validFrom(null),
										validTo(null),
										sunday("08:01", "18:31"),
										monday("08:02", "18:32"),
										tuesday("08:03", "18:33"),
										wednesday("08:04", "18:34"),
										thursday("08:05", "18:35"),
										friday("08:06", "18:36"),
										saturday("08:07", "18:37"))
						)
				)
		);

		//Exception should present null for unset time for a day, as long as not both times are null for a day
		result.add(
				locationTimes(
						locationId(9),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								base(
										sunday("06:01", "16:31"),
										monday("06:02", "16:32"),
										tuesday("06:03", "16:33"),
										wednesday("06:04", "16:34"),
										thursday("06:05", "16:35"),
										friday("06:06", "16:36"),
										saturday("06:07", "16:37")),
								exception(
										validFrom("2017-10-11"),
										validTo("2017-10-17"),
										sunday(null, "18:31"),
										monday("08:02", null),
										tuesday(null, "18:33"),
										wednesday("08:04", null),
										thursday(null, "18:35"),
										friday("08:06", null),
										saturday(null, "18:37"))
						)
				)
		);

		//Exception should not present days that are not set at all
		result.add(
				locationTimes(
						locationId(10),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								base(
										sunday("06:01", "16:31"),
										monday("06:02", "16:32"),
										tuesday("06:03", "16:33"),
										wednesday("06:04", "16:34"),
										thursday("06:05", "16:35"),
										friday("06:06", "16:36"),
										saturday("06:07", "16:37")),
								exception(
										validFrom("2017-10-11"),
										validTo("2017-10-17"),
										sunday("08:01", "18:31"),
										null,
										tuesday("08:03", "18:33"),
										null,
										thursday("08:05", "18:35"),
										null,
										saturday("08:07", "18:37"))
						)
				)
		);

		//Exception should not present days for which none of the times are set
		result.add(
				locationTimes(
						locationId(11),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								base(
										sunday("06:01", "16:31"),
										monday("06:02", "16:32"),
										tuesday("06:03", "16:33"),
										wednesday("06:04", "16:34"),
										thursday("06:05", "16:35"),
										friday("06:06", "16:36"),
										saturday("06:07", "16:37")),
								exception(
										validFrom("2017-10-11"),
										validTo("2017-10-17"),
										sunday("08:01", "18:31"),
										monday(null, null),
										tuesday("08:03", "18:33"),
										wednesday(null, null),
										thursday("08:05", "18:35"),
										friday(null, null),
										saturday("08:07", "18:37"))
						)
				)
		);

		//If none of the days have any time set the "exception" field is ignored - days are stored with null values
		result.add(
				locationTimes(
						locationId(12),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								base(
										sunday("06:01", "16:31"),
										monday("06:02", "16:32"),
										tuesday("06:03", "16:33"),
										wednesday("06:04", "16:34"),
										thursday("06:05", "16:35"),
										friday("06:06", "16:36"),
										saturday("06:07", "16:37")),
								exception(
										validFrom("2017-10-11"),
										validTo("2017-10-17"),
										sunday(null, null),
										monday(null, null),
										tuesday(null, null),
										wednesday(null, null),
										thursday(null, null),
										friday(null, null),
										saturday(null, null))
						)
				)
		);

		//If none of the days have any time set the "exception" field is ignored - days are not stored
		result.add(
				locationTimes(
						locationId(13),
						tradingHours(
								lastUpdated(LAST_UPDATED),
								base(
										sunday("06:01", "16:31"),
										monday("06:02", "16:32"),
										tuesday("06:03", "16:33"),
										wednesday("06:04", "16:34"),
										thursday("06:05", "16:35"),
										friday("06:06", "16:36"),
										saturday("06:07", "16:37")),
								exception(
										validFrom("2017-10-11"),
										validTo("2017-10-17"),
										null,
										null,
										null,
										null,
										null,
										null,
										null)
						)
				)
		);

		return result;
	}

	private static String locationId(int orderNumber) {
		return valueOf(LOCATION_ID_BASE + orderNumber);
	}
}
