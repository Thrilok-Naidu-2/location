package com.marksandspencer.location.testdata;

import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.domain.location.times.OperationalTimesSchedule;
import com.marksandspencer.location.domain.location.times.WeeklySchedule;
import com.marksandspencer.location.domain.location.times.WeeklyScheduleExceptionLocationTime;
import com.marksandspencer.location.domain.location.times.ui.LocationTimesUI;

import static com.marksandspencer.location.testdata.LocationTimesFactory.base;
import static com.marksandspencer.location.testdata.LocationTimesFactory.exception;
import static com.marksandspencer.location.testdata.LocationTimesFactory.friday;
import static com.marksandspencer.location.testdata.LocationTimesFactory.locationTimes;
import static com.marksandspencer.location.testdata.LocationTimesFactory.monday;
import static com.marksandspencer.location.testdata.LocationTimesFactory.saturday;
import static com.marksandspencer.location.testdata.LocationTimesFactory.sunday;
import static com.marksandspencer.location.testdata.LocationTimesFactory.thursday;
import static com.marksandspencer.location.testdata.LocationTimesFactory.tradingHours;
import static com.marksandspencer.location.testdata.LocationTimesFactory.tuesday;
import static com.marksandspencer.location.testdata.LocationTimesFactory.validFrom;
import static com.marksandspencer.location.testdata.LocationTimesFactory.validTo;
import static com.marksandspencer.location.testdata.LocationTimesFactory.wednesday;
import static com.marksandspencer.location.testdata.LocationTimesUIFactory.coreHours;
import static com.marksandspencer.location.testdata.LocationTimesUIFactory.facilities;
import static com.marksandspencer.location.testdata.LocationTimesUIFactory.hourTypes;
import static com.marksandspencer.location.testdata.LocationTimesUIFactory.locationTimesUI;
import static com.marksandspencer.location.testdata.LocationTimesUIFactory.services;
import static com.marksandspencer.location.testdata.LocationTimesUIFactory.specialHours;
import static java.lang.String.valueOf;


@SuppressWarnings({"MultipleStringLiterals"})
public class LocationTimesTestDataFactory {

    private static final OperationalTimesSchedule NO_TRADING_HOURS = null;

    private static final WeeklySchedule NO_BASE = null;

    private static final WeeklyScheduleExceptionLocationTime NO_EXCEPTION = null;

    private static final String DEFAULT_LOCATION_ID = "5012068013798";

    private static final long LOCATION_ID_BASE = 1000000004396L;

    private static final String DEFAULT_LOCATION_ID1 = "1000000004399";

    private static final String DEFAULT_SAP_SITE_CODE = "0439";

    private static final String DEFAULT_NAME = "Marble Arch";

    private static final String HOUR_TYPE_ID = "STORE_OPEN_HOURS";

    private static final String HOUR_TYPE_NAME = "Store Opening Hours";

    /**
     * create a mock list of locationTimes.
     *
     * @return @link LocationTimes}
     */
    public static LocationTimes getDefaultLocationTimes() {
        return locationTimes(
                DEFAULT_LOCATION_ID,
                tradingHours(
                        base(
                                sunday("10:30", "16:31"),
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
                ));
    }

    /**
     * create a mock list of locationTimes.
     *
     * @return @link LocationTimes}
     */
    public static LocationTimesUI getDefaultLocationTimesUI() {
        return locationTimesUI(
                DEFAULT_LOCATION_ID1,
                DEFAULT_SAP_SITE_CODE,
                DEFAULT_NAME,
                facilities("FCT_CARPRK", "Car parking"),
                services("SVC_BANK", "M&S Bank"),
                hourTypes(
                        HOUR_TYPE_ID,
                        HOUR_TYPE_NAME,
                        coreHours("sunday", "06:01", "16:31"),
                        specialHours("sunday", "description test", "open", "2016-08-29", "10:30", "16:31")
                ));
    }


    public static LocationTimes createLocationTimesWithNoTradingHours() {
        return locationTimes(locationId(1), NO_TRADING_HOURS);
    }

    public static LocationTimes createLocationTimesWithEmptyTradingHours() {
        return locationTimes(locationId(2), tradingHours(
                NO_BASE,
                NO_EXCEPTION

        ));
    }

    public static LocationTimes createLocationTimesWithNoException() {
        return locationTimes(
                locationId(3),
                tradingHours(
                        base(
                                sunday("06:01", "16:31"),
                                monday("06:02", "16:32"),
                                tuesday("06:03", "16:33"),
                                wednesday("06:04", "16:34"),
                                thursday("06:05", "16:35"),
                                friday("06:06", "16:36"),
                                saturday("06:07", "16:37")),
                        NO_EXCEPTION

                ));
    }

    public static LocationTimes createLocationTimesWithOneException() {
        return locationTimes(
                locationId(4),
                tradingHours(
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
                ));
    }

    public static LocationTimes createLocationTimesWithMoreExceptions() {
        return locationTimes(
                locationId(5),
                tradingHours(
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
                ));
    }

    public static LocationTimes createLocationTimesWithNoTimeInBase() {
        return locationTimes(
                locationId(6),
                tradingHours(
                        base(
                                sunday(null, null),
                                monday(null, null),
                                tuesday(null, null),
                                wednesday(null, null),
                                thursday(null, null),
                                friday(null, null),
                                saturday(null, null)),
                        NO_EXCEPTION
                ));
    }

    public static LocationTimes createLocationTimesWithNoExceptionStartOrEndTime() {
        return locationTimes(
                locationId(8),
                tradingHours(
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
                ));
    }

    public static LocationTimes createLocationTimesWithFewDaysNotSetInException() {
        return locationTimes(
                locationId(9),
                tradingHours(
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
                ));
    }

    public static LocationTimes createLocationTimesWithNoExceptionStartAndEndTime() {
        return locationTimes(
                locationId(10),
                tradingHours(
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
                ));

    }

    public static LocationTimes createLocationTimesWithNullDaysSetInException() {
        return locationTimes(
                locationId(11),
                tradingHours(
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
                ));
    }

    public static LocationTimes createLocationTimesWithNoDaysSetInException() {
        return locationTimes(
                locationId(12),
                tradingHours(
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
                ));
    }

    private static String locationId(int orderNumber) {
        return valueOf(LOCATION_ID_BASE + orderNumber);
    }
}