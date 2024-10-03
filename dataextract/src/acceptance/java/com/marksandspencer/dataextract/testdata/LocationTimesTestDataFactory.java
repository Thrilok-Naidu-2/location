package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.location.times.LocationTimes;
import com.marksandspencer.dataextract.domain.location.times.OperationalTimesSchedule;
import com.marksandspencer.dataextract.domain.location.times.ScheduleTimes;
import com.marksandspencer.dataextract.domain.location.times.WeeklySchedule;
import com.marksandspencer.dataextract.domain.location.times.WeeklyScheduleExceptionLocationTimes;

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

    LocationTimesTestDataFactory() {
    }

    private static final long LOCATION_ID_BASE = 1000000004396L;

    private static final OperationalTimesSchedule NO_TRADING_HOURS = null;

    private static final Instant NO_LAST_UPDATED = null;

    private static final WeeklySchedule NO_BASE = null;

    private static final WeeklyScheduleExceptionLocationTimes NO_EXCEPTION = null;

    private static final String LAST_UPDATED = "2017-09-18T15:00:41Z";

    private static final String SIX_ONE = "06:01";

    private static final String SIX_TWO = "06:02";

    private static final String SIX_THREE = "06:03";

    private static final String SIX_FOUR = "06:04";

    private static final String SIX_FIVE = "06:05";

    private static final String SIX_SIX = "06:06";

    private static final String SIX_SEVEN = "06:07";

    private static final String SIXTEEN_THIRTY_ONE = "16:31";

    private static final String SIXTEEN_THIRTY_TWO = "16:32";

    private static final String SIXTEEN_THIRTY_THREE = "16:33";

    private static final String SIXTEEN_THIRTY_FOUR = "16:34";

    private static final String SIXTEEN_THIRTY_FIVE = "16:35";

    private static final String SIXTEEN_THIRTY_SIX = "16:36";

    private static final String SIXTEEN_THIRTY_SEVEN = "16:37";

    private static final String FROM_DATE_ELEVEN = "2017-10-11";

    private static final String FROM_DATE_TWELVE = "2017-11-12";

    private static final String VALID_TO_SEVENTEEN = "2017-10-17";

    private static final String VALID_TO_EIGHTEEN = "2017-11-18";

    private static final String EIGHT_ONE = "08:01";

    private static final String EIGHT_TWO = "08:02";

    private static final String EIGHT_THREE = "08:03";

    private static final String EIGHT_FOUR = "08:04";

    private static final String EIGHT_FIVE = "08:05";

    private static final String EIGHT_SIX = "08:06";

    private static final String EIGHT_SEVEN = "08:07";

    private static final String EIGHTEEN_THIRTY_ONE = "18:31";

    private static final String EIGHTEEN_THIRTY_TWO = "18:32";

    private static final String EIGHTEEN_THIRTY_THREE = "18:33";

    private static final String EIGHTEEN_THIRTY_FOUR = "18:34";

    private static final String EIGHTEEN_THIRTY_FIVE = "18:35";

    private static final String EIGHTEEN_THIRTY_SIX = "18:36";

    private static final String EIGHTEEN_THIRTY_SEVEN = "18:37";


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
                                        sunday(SIX_ONE, SIXTEEN_THIRTY_ONE),
                                        monday(SIX_TWO, SIXTEEN_THIRTY_TWO),
                                        tuesday(SIX_THREE, SIXTEEN_THIRTY_THREE),
                                        wednesday(SIX_FOUR, SIXTEEN_THIRTY_FOUR),
                                        thursday(SIX_FIVE, SIXTEEN_THIRTY_FIVE),
                                        friday(SIX_SIX, SIXTEEN_THIRTY_SIX),
                                        saturday(SIX_SEVEN, SIXTEEN_THIRTY_SEVEN)),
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
                                        sunday(SIX_ONE, SIXTEEN_THIRTY_ONE),
                                        monday(SIX_TWO, SIXTEEN_THIRTY_TWO),
                                        tuesday(SIX_THREE, SIXTEEN_THIRTY_THREE),
                                        wednesday(SIX_FOUR, SIXTEEN_THIRTY_FOUR),
                                        thursday(SIX_FIVE, SIXTEEN_THIRTY_FIVE),
                                        friday(SIX_SIX, SIXTEEN_THIRTY_SIX),
                                        saturday(SIX_SEVEN, SIXTEEN_THIRTY_SEVEN)),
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
                                        sunday(SIX_ONE, SIXTEEN_THIRTY_ONE),
                                        monday(SIX_TWO, SIXTEEN_THIRTY_TWO),
                                        tuesday(SIX_THREE, SIXTEEN_THIRTY_THREE),
                                        wednesday(SIX_FOUR, SIXTEEN_THIRTY_FOUR),
                                        thursday(SIX_FIVE, SIXTEEN_THIRTY_FIVE),
                                        friday(SIX_SIX, SIXTEEN_THIRTY_SIX),
                                        saturday(SIX_SEVEN, SIXTEEN_THIRTY_SEVEN)),
                                exception(
                                        validFrom(FROM_DATE_ELEVEN),
                                        validTo(VALID_TO_SEVENTEEN),
                                        createScheduleTimes(
                                                sunday(EIGHT_ONE, EIGHTEEN_THIRTY_ONE),
                                                monday(EIGHT_TWO, EIGHTEEN_THIRTY_TWO),
                                                tuesday(EIGHT_THREE, EIGHTEEN_THIRTY_THREE),
                                                wednesday(EIGHT_FOUR, EIGHTEEN_THIRTY_FOUR),
                                                thursday(EIGHT_FIVE, EIGHTEEN_THIRTY_FIVE),
                                                friday(EIGHT_SIX, EIGHTEEN_THIRTY_SIX),
                                                saturday(EIGHT_SEVEN, EIGHTEEN_THIRTY_SEVEN)))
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
                                        sunday(SIX_ONE, SIXTEEN_THIRTY_ONE),
                                        monday(SIX_TWO, SIXTEEN_THIRTY_TWO),
                                        tuesday(SIX_THREE, SIXTEEN_THIRTY_THREE),
                                        wednesday(SIX_FOUR, SIXTEEN_THIRTY_FOUR),
                                        thursday(SIX_FIVE, SIXTEEN_THIRTY_FIVE),
                                        friday(SIX_SIX, SIXTEEN_THIRTY_SIX),
                                        saturday(SIX_SEVEN, SIXTEEN_THIRTY_SEVEN)),
                                exception(
                                        validFrom(FROM_DATE_ELEVEN),
                                        validTo(VALID_TO_SEVENTEEN),
                                        createScheduleTimes(
                                                sunday(EIGHT_ONE, EIGHTEEN_THIRTY_ONE),
                                                monday(EIGHT_TWO, EIGHTEEN_THIRTY_TWO),
                                                tuesday(EIGHT_THREE, EIGHTEEN_THIRTY_THREE),
                                                wednesday(EIGHT_FOUR, EIGHTEEN_THIRTY_FOUR),
                                                thursday(EIGHT_FIVE, EIGHTEEN_THIRTY_FIVE),
                                                friday(EIGHT_SIX, EIGHTEEN_THIRTY_SIX),
                                                saturday(EIGHT_SEVEN, EIGHTEEN_THIRTY_SEVEN))),
                                exception(
                                        validFrom(FROM_DATE_TWELVE),
                                        validTo(VALID_TO_EIGHTEEN),
                                        createScheduleTimes(
                                                sunday("09:01", "19:31"),
                                                monday("09:02", "19:32"),
                                                tuesday("09:03", "19:33"),
                                                wednesday("09:04", "19:34"),
                                                thursday("09:05", "19:35"),
                                                friday("09:06", "19:36"),
                                                saturday("09:07", "19:37")))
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

        //Exception should present null for unset time for a day, as long as not both times are null for a day
        result.add(
                locationTimes(
                        locationId(9),
                        tradingHours(
                                lastUpdated(LAST_UPDATED),
                                base(
                                        sunday(SIX_ONE, SIXTEEN_THIRTY_ONE),
                                        monday(SIX_TWO, SIXTEEN_THIRTY_TWO),
                                        tuesday(SIX_THREE, SIXTEEN_THIRTY_THREE),
                                        wednesday(SIX_FOUR, SIXTEEN_THIRTY_FOUR),
                                        thursday(SIX_FIVE, SIXTEEN_THIRTY_FIVE),
                                        friday(SIX_SIX, SIXTEEN_THIRTY_SIX),
                                        saturday(SIX_SEVEN, SIXTEEN_THIRTY_SEVEN)),
                                exception(
                                        validFrom(FROM_DATE_ELEVEN),
                                        validTo(VALID_TO_SEVENTEEN),
                                        createScheduleTimes(
                                                sunday(null, EIGHTEEN_THIRTY_ONE),
                                                monday(EIGHT_TWO, null),
                                                tuesday(null, EIGHTEEN_THIRTY_THREE),
                                                wednesday(EIGHT_FOUR, null),
                                                thursday(null, EIGHTEEN_THIRTY_FIVE),
                                                friday(EIGHT_SIX, null),
                                                saturday(null, EIGHTEEN_THIRTY_SEVEN)))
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
                                        sunday(SIX_ONE, SIXTEEN_THIRTY_ONE),
                                        monday(SIX_TWO, SIXTEEN_THIRTY_TWO),
                                        tuesday(SIX_THREE, SIXTEEN_THIRTY_THREE),
                                        wednesday(SIX_FOUR, SIXTEEN_THIRTY_FOUR),
                                        thursday(SIX_FIVE, SIXTEEN_THIRTY_FIVE),
                                        friday(SIX_SIX, SIXTEEN_THIRTY_SIX),
                                        saturday(SIX_SEVEN, SIXTEEN_THIRTY_SEVEN)),
                                exception(
                                        validFrom(FROM_DATE_ELEVEN),
                                        validTo(VALID_TO_SEVENTEEN),
                                        createScheduleTimes(
                                                sunday(EIGHT_ONE, EIGHTEEN_THIRTY_ONE),
                                                null,
                                                tuesday(EIGHT_THREE, EIGHTEEN_THIRTY_THREE),
                                                null,
                                                thursday(EIGHT_FIVE, EIGHTEEN_THIRTY_FIVE),
                                                null,
                                                saturday(EIGHT_SEVEN, EIGHTEEN_THIRTY_SEVEN)))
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
                                        sunday(SIX_ONE, SIXTEEN_THIRTY_ONE),
                                        monday(SIX_TWO, SIXTEEN_THIRTY_TWO),
                                        tuesday(SIX_THREE, SIXTEEN_THIRTY_THREE),
                                        wednesday(SIX_FOUR, SIXTEEN_THIRTY_FOUR),
                                        thursday(SIX_FIVE, SIXTEEN_THIRTY_FIVE),
                                        friday(SIX_SIX, SIXTEEN_THIRTY_SIX),
                                        saturday(SIX_SEVEN, SIXTEEN_THIRTY_SEVEN)),
                                exception(
                                        validFrom(FROM_DATE_ELEVEN),
                                        validTo(VALID_TO_SEVENTEEN),
                                        createScheduleTimes(
                                                sunday(EIGHT_ONE, EIGHTEEN_THIRTY_ONE),
                                                monday(null, null),
                                                tuesday(EIGHT_THREE, EIGHTEEN_THIRTY_THREE),
                                                wednesday(null, null),
                                                thursday(EIGHT_FIVE, EIGHTEEN_THIRTY_FIVE),
                                                friday(null, null),
                                                saturday(EIGHT_SEVEN, EIGHTEEN_THIRTY_SEVEN)))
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
                                        sunday(SIX_ONE, SIXTEEN_THIRTY_ONE),
                                        monday(SIX_TWO, SIXTEEN_THIRTY_TWO),
                                        tuesday(SIX_THREE, SIXTEEN_THIRTY_THREE),
                                        wednesday(SIX_FOUR, SIXTEEN_THIRTY_FOUR),
                                        thursday(SIX_FIVE, SIXTEEN_THIRTY_FIVE),
                                        friday(SIX_SIX, SIXTEEN_THIRTY_SIX),
                                        saturday(SIX_SEVEN, SIXTEEN_THIRTY_SEVEN)),
                                exception(
                                        validFrom(FROM_DATE_ELEVEN),
                                        validTo(VALID_TO_SEVENTEEN),
                                        createScheduleTimes(
                                                sunday(null, null),
                                                monday(null, null),
                                                tuesday(null, null),
                                                wednesday(null, null),
                                                thursday(null, null),
                                                friday(null, null),
                                                saturday(null, null)))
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
                                        sunday(SIX_ONE, SIXTEEN_THIRTY_ONE),
                                        monday(SIX_TWO, SIXTEEN_THIRTY_TWO),
                                        tuesday(SIX_THREE, SIXTEEN_THIRTY_THREE),
                                        wednesday(SIX_FOUR, SIXTEEN_THIRTY_FOUR),
                                        thursday(SIX_FIVE, SIXTEEN_THIRTY_FIVE),
                                        friday(SIX_SIX, SIXTEEN_THIRTY_SIX),
                                        saturday(SIX_SEVEN, SIXTEEN_THIRTY_SEVEN)),
                                exception(
                                        validFrom(FROM_DATE_ELEVEN),
                                        validTo(VALID_TO_SEVENTEEN),
                                        createScheduleTimes(
                                                null,
                                                null,
                                                null,
                                                null,
                                                null,
                                                null,
                                                null))
                        )
                )
        );

        return result;
    }

    private static List<ScheduleTimes> createScheduleTimes(ScheduleTimes sunday, ScheduleTimes monday, ScheduleTimes tuesday, ScheduleTimes wednesday, ScheduleTimes thursday, ScheduleTimes friday, ScheduleTimes saturday) {

        List<ScheduleTimes> scheduleTimes = new ArrayList<>();
        scheduleTimes.add(sunday);
        scheduleTimes.add(monday);
        scheduleTimes.add(tuesday);
        scheduleTimes.add(wednesday);
        scheduleTimes.add(thursday);
        scheduleTimes.add(friday);
        scheduleTimes.add(saturday);

        return scheduleTimes;
    }

    private static String locationId(int orderNumber) {
        return valueOf(LOCATION_ID_BASE + orderNumber);
    }
}
