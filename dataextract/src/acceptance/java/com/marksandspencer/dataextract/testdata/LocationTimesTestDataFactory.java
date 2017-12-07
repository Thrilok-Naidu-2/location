package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.location.times.LocationTimes;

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

public class LocationTimesTestDataFactory {

	private static final String LOCATION_ID = "1000000004396";

	private static final String LAST_UPDATED = "2017-09-18T15:00:41Z";

	public static LocationTimes createDefaultTestLocationTimes() {

		return
				locationTimes(
						LOCATION_ID,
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
										validTo("2017-11-12"),
										sunday("08:01", "18:31"),
										monday("08:02", "18:32"),
										tuesday("08:03", "18:33"),
										wednesday("08:04", "18:34"),
										thursday("08:05", "18:35"),
										friday("08:06", "18:36"),
										saturday("08:07", "18:37")),
								exception(
										validFrom("2017-10-12"),
										validTo("2017-11-13"),
										sunday("09:01", "19:31"),
										monday("09:02", "19:32"),
										tuesday("09:03", "19:33"),
										wednesday("09:04", "19:34"),
										thursday("09:05", "19:35"),
										friday("09:06", "19:36"),
										saturday("09:07", "19:37"))
						)
				);
	}
}
