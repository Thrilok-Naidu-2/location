package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.GoodsReceipt;
import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.marksandspencer.extractor.domain.kafka.I005Message.Site;
import com.marksandspencer.extractor.domain.kafka.I005MessageFactory.SiteId;
import com.marksandspencer.extractor.domain.kafka.TimeRange;
import com.marksandspencer.extractor.domain.kafka.TradingHoursExceptionKafka;
import com.marksandspencer.extractor.domain.persistence.LocationTimes;
import com.marksandspencer.extractor.domain.persistence.WeeklySchedule;
import com.marksandspencer.extractor.domain.persistence.WeeklyScheduleExceptionLocation;
import com.marksandspencer.extractor.exception.MessageValidationException;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_base;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_createdAt;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_exception;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_friday;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_message;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_messageId;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_monday;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_saturday;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_site;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_siteId;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_sunday;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_thursday;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_tuesday;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_validFrom;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_validTo;
import static com.marksandspencer.extractor.domain.kafka.I005MessageFactory.i005_wednesday;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.base;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.exception;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.friday;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.lastUpdatedSource;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.locationTimes;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.monday;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.saturday;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.sunday;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.thursday;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.tradingHours;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.tuesday;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.validFrom;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.validTo;
import static com.marksandspencer.extractor.domain.persistence.LocationTimesFactory.wednesday;
import static java.util.Arrays.asList;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"MultipleStringLiterals"})
public class I005MessageParserTest {

    private static final String NO_CREATED_AT_TIMESTAMP = null;

    private static final String NOT_DEFINED_LAST_UPDATED_SOURCE = "1970-01-01T00:00:00Z";

    private static final String MESSAGE_ID = "58A21E99F2840C30E10080000A9020E8";

    private static final String NOT_DEFINED_MESSAGE_ID = null;

    private static final String DEFAULT_MESSAGE_ID = "NotDefined";

    private static final String MESSAGE_CREATED_AT = "2017-09-18T15:00:41";

    private static final String MESSAGE_CREATED_AT_PARSED = "2017-09-18T15:00:41Z";

    private static final SiteId SITE_1_ID = i005_siteId("1000000", "00439", "6");

    private static final SiteId SITE_2_ID = i005_siteId("1000000", "00439", "7");

    private static final String SITE_1_ID_PARSED = "1000000004396";

    private static final String SITE_2_ID_PARSED = "1000000004397";

    private static final GoodsReceipt NO_BASE_FOR_SITE = null;

    private static final TradingHoursExceptionKafka NO_EXCEPTION_FOR_SITE = null;

    private static final WeeklySchedule NO_BASE_FOR_LOCATION = null;

    private static final WeeklyScheduleExceptionLocation NO_EXCEPTION_FOR_LOCATION = null;

    private static final TimeRange NO_DAILY_SCHEDULE = null;

    private I005Message message;

    private List<LocationTimes> result;

    @Mock
    private Site mockSite;

    @Mock
    private I005MessageValidator i005MessageValidator;

    private I005MessageParser i005MessageParser;

    @BeforeEach
    public void setUp() {
        i005MessageParser = new I005MessageParser(i005MessageValidator, new CommonUtils());
    }

    @Test
    public void oneSiteWithoutBase() {

        givenDefaultSiteWith(
                NO_BASE_FOR_SITE
        );

        whenMessageParsedSuccessfully();

        expectedDefaultLocationWith(
                NO_BASE_FOR_LOCATION
        );
    }

    @Test
    public void oneSiteWithBaseOnly() {

        givenDefaultSiteWith(
                siteBase1()
        );

        whenMessageParsedSuccessfully();

        expectedDefaultLocationWith(
                locationBase1()
        );
    }

    @Test
    public void oneSiteWithBaseAndSingleException() {

        givenDefaultSiteWith(
                siteBase1(),
                siteException1()
        );

        whenMessageParsedSuccessfully();

        expectedDefaultLocationWith(
                locationBase1(),
                locationException1()
        );
    }

    @Test
    public void oneSiteWithBaseAndMultipleExceptions() {

        givenDefaultSiteWith(
                siteBase1(),
                siteException1(),
                siteException2()
        );

        whenMessageParsedSuccessfully();

        expectedDefaultLocationWith(
                locationBase1(),
                locationException1(),
                locationException2()
        );
    }

    @Test
    public void twoSitesWithoutBase() {

        givenTwoDefaultSitesWith(
                NO_BASE_FOR_SITE,
                NO_EXCEPTION_FOR_SITE,
                NO_BASE_FOR_SITE,
                NO_EXCEPTION_FOR_SITE
        );

        whenMessageParsedSuccessfully();

        expectedTwoDefaultLocationsWith(
                NO_BASE_FOR_LOCATION,
                NO_EXCEPTION_FOR_LOCATION,
                NO_BASE_FOR_LOCATION,
                NO_EXCEPTION_FOR_LOCATION
        );
    }

    @Test
    public void twoSitesWithBaseOnly() {

        givenTwoDefaultSitesWith(
                siteBase1(),
                NO_EXCEPTION_FOR_SITE,
                siteBase2(),
                NO_EXCEPTION_FOR_SITE
        );

        whenMessageParsedSuccessfully();

        expectedTwoDefaultLocationsWith(
                locationBase1(),
                NO_EXCEPTION_FOR_LOCATION,
                locationBase2(),
                NO_EXCEPTION_FOR_LOCATION
        );
    }

    @Test
    public void twoSitesWithBaseAndException() {

        givenTwoDefaultSitesWith(
                siteBase1(),
                siteException1(),
                siteBase2(),
                siteException2()
        );

        whenMessageParsedSuccessfully();

        expectedTwoDefaultLocationsWith(
                locationBase1(),
                locationException1(),
                locationBase2(),
                locationException2()
        );
    }

    @Test
    public void messageValidationException() {

        givenDefaultSiteWith(
                siteBase1(),
                siteException1()
        );

        assertThrows(MessageValidationException.class,
                () -> whenMessageValidationErrorOccursDuringParsing());
    }

    @Test
    public void messageCanHaveNoTimeStamp() {

        given(
                i005_message(
                        NO_CREATED_AT_TIMESTAMP,
                        MESSAGE_ID,
                        i005_site(
                                SITE_1_ID,
                                siteBase1(),
                                siteException1()
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(NOT_DEFINED_LAST_UPDATED_SOURCE),
                                MESSAGE_ID,
                                locationBase1(),
                                locationException1()
                        )
                )
        );
    }

    @Test
    public void messageCanHaveNoTimeStampAndMessageId() {

        given(
                i005_message(
                        NO_CREATED_AT_TIMESTAMP,
                        NOT_DEFINED_MESSAGE_ID,
                        i005_site(
                                SITE_1_ID,
                                siteBase1(),
                                siteException1()
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(NOT_DEFINED_LAST_UPDATED_SOURCE),
                                DEFAULT_MESSAGE_ID,
                                locationBase1(),
                                locationException1()
                        )
                )
        );
    }

    @Test
    public void invalidSitesAreSkipped() {
        givenTwoDefaultSitesWith(
                siteBase1(),
                siteException1(),
                siteBase2(),
                siteException2()
        );

        whenParsingButSite1IsInvalid();

        expectedDefaultLocationAs(
                SITE_2_ID_PARSED,
                locationBase2(),
                locationException2()
        );
    }

    @Test
    public void sitesWithParsingExceptionsAreSkipped() {
        givenTwoDefaultSitesWith(
                siteBase1(),
                siteException1(),
                siteBase2(),
                siteException2()
        );

        whenParsingButSite1HasParsingException();

        expectedDefaultLocationAs(
                SITE_2_ID_PARSED,
                locationBase2(),
                locationException2()
        );
    }

    @Test
    public void timeFormatExceptionsAreNotPropagated() {

        String incorrect = "incorrect";

        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        MESSAGE_ID,
                        i005_site(
                                SITE_1_ID,
                                i005_base(
                                        i005_sunday("060100", incorrect),
                                        i005_monday(incorrect, "163200"),
                                        i005_tuesday("060300", incorrect),
                                        i005_wednesday(incorrect, "163400"),
                                        i005_thursday("060500", incorrect),
                                        i005_friday(incorrect, "163600"),
                                        i005_saturday("060700", incorrect)),
                                i005_exception(
                                        i005_validFrom("20171011"),
                                        i005_validTo("20171112"),
                                        i005_sunday(incorrect, "183100"),
                                        i005_monday("080200", incorrect),
                                        i005_tuesday(incorrect, "183300"),
                                        i005_wednesday("080400", incorrect),
                                        i005_thursday(incorrect, "183500"),
                                        i005_friday("080600", incorrect),
                                        i005_saturday(incorrect, "183700"))
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                base(
                                        sunday("06:01", null),
                                        monday(null, "16:32"),
                                        tuesday("06:03", null),
                                        wednesday(null, "16:34"),
                                        thursday("06:05", null),
                                        friday(null, "16:36"),
                                        saturday("06:07", null)),
                                exception(
                                        validFrom("2017-10-11"),
                                        validTo("2017-11-12"),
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
    }

    @Test
    public void dateFormatExceptionForValidFromDateIsNotPropagatedButMakesExceptionInvalid() {
        String incorrect = "incorrect";
        assertInvalidDatesForExceptionMakesExceptionIgnored(incorrect, "20171112");
    }

    @Test
    public void dateFormatExceptionForValidToDateIsNotPropagatedButMakesExceptionInvalid() {
        String incorrect = "incorrect";
        assertInvalidDatesForExceptionMakesExceptionIgnored("20171011", incorrect);
    }

    @Test
    public void blankValidFromDateMakesExceptionInvalid() {
        String blank = " ";
        assertInvalidDatesForExceptionMakesExceptionIgnored(blank, "20171112");
    }

    @Test
    public void blankValidToDateMakesExceptionInvalid() {
        String blank = " ";
        assertInvalidDatesForExceptionMakesExceptionIgnored("20171011", blank);
    }

    @Test
    public void unsetValidFromDateMakesExceptionInvalid() {
        assertInvalidDatesForExceptionMakesExceptionIgnored(null, "20171112");
    }

    @Test
    public void unsetValidToDateMakesExceptionInvalid() {
        assertInvalidDatesForExceptionMakesExceptionIgnored("20171011", null);
    }

    private void assertInvalidDatesForExceptionMakesExceptionIgnored(String validFrom, String validTo) {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                siteBase1(),
                                i005_exception(
                                        i005_validFrom(validFrom),
                                        i005_validTo(validTo),
                                        i005_sunday("080100", "183100"),
                                        i005_monday("080200", "183200"),
                                        i005_tuesday("080300", "183300"),
                                        i005_wednesday("080400", "183400"),
                                        i005_thursday("080500", "183500"),
                                        i005_friday("080600", "183600"),
                                        i005_saturday("080700", "183700"))
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                locationBase1(),
                                NO_EXCEPTION_FOR_LOCATION
                        )
                )
        );
    }

    @Test
    public void whenTimeFieldsAreNotSetTheyAreParsedAsNull() {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                i005_base(
                                        i005_sunday("060100", null),
                                        i005_monday(null, "163200"),
                                        i005_tuesday("060300", null),
                                        i005_wednesday(null, "163400"),
                                        i005_thursday("060500", null),
                                        i005_friday(null, "163600"),
                                        i005_saturday("060700", null)),
                                i005_exception(
                                        i005_validFrom("20171011"),
                                        i005_validTo("20171112"),
                                        i005_sunday(null, "183100"),
                                        i005_monday("080200", null),
                                        i005_tuesday(null, "183300"),
                                        i005_wednesday("080400", null),
                                        i005_thursday(null, "183500"),
                                        i005_friday("080600", null),
                                        i005_saturday(null, "183700"))
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                base(
                                        sunday("06:01", null),
                                        monday(null, "16:32"),
                                        tuesday("06:03", null),
                                        wednesday(null, "16:34"),
                                        thursday("06:05", null),
                                        friday(null, "16:36"),
                                        saturday("06:07", null)),
                                exception(
                                        validFrom("2017-10-11"),
                                        validTo("2017-11-12"),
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
    }

    @Test
    public void whenTimeFieldsAreBlankTheyAreParsedAsNull() {

        String blank = " ";

        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                i005_base(
                                        i005_sunday("060100", blank),
                                        i005_monday(blank, "163200"),
                                        i005_tuesday("060300", blank),
                                        i005_wednesday(blank, "163400"),
                                        i005_thursday("060500", blank),
                                        i005_friday(blank, "163600"),
                                        i005_saturday("060700", blank)),
                                i005_exception(
                                        i005_validFrom("20171011"),
                                        i005_validTo("20171112"),
                                        i005_sunday(blank, "183100"),
                                        i005_monday("080200", blank),
                                        i005_tuesday(blank, "183300"),
                                        i005_wednesday("080400", blank),
                                        i005_thursday(blank, "183500"),
                                        i005_friday("080600", blank),
                                        i005_saturday(blank, "183700"))
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                base(
                                        sunday("06:01", null),
                                        monday(null, "16:32"),
                                        tuesday("06:03", null),
                                        wednesday(null, "16:34"),
                                        thursday("06:05", null),
                                        friday(null, "16:36"),
                                        saturday("06:07", null)),
                                exception(
                                        validFrom("2017-10-11"),
                                        validTo("2017-11-12"),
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
    }

    @Test
    public void whenNoneOfTheTimesAreSetForADayOfBaseTheDayIsPresentWithNullTimes() {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                i005_base(
                                        i005_sunday("060100", "163100"),
                                        i005_monday(null, null),
                                        i005_tuesday("060300", "163300"),
                                        i005_wednesday(null, null),
                                        i005_thursday("060500", "163500"),
                                        i005_friday(null, null),
                                        i005_saturday("060700", "163700")),
                                siteException1()
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                base(
                                        sunday("06:01", "16:31"),
                                        monday(null, null),
                                        tuesday("06:03", "16:33"),
                                        wednesday(null, null),
                                        thursday("06:05", "16:35"),
                                        friday(null, null),
                                        saturday("06:07", "16:37")),
                                locationException1()
                        )
                )
        );
    }

    @Test
    public void whenNoneOfTheTimesAreSetForAllDaysOfBaseTheDaysArePresentWithNullTimes() {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                i005_base(
                                        i005_sunday(null, null),
                                        i005_monday(null, null),
                                        i005_tuesday(null, null),
                                        i005_wednesday(null, null),
                                        i005_thursday(null, null),
                                        i005_friday(null, null),
                                        i005_saturday(null, null)),
                                siteException1()
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                base(
                                        sunday(null, null),
                                        monday(null, null),
                                        tuesday(null, null),
                                        wednesday(null, null),
                                        thursday(null, null),
                                        friday(null, null),
                                        saturday(null, null)),
                                locationException1()
                        )
                )
        );
    }

    @Test
    public void whenNoneOfTheTimesAreSetForADayOfAnExceptionTheDayIsNotSet() {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                siteBase1(),
                                i005_exception(
                                        i005_validFrom("20171011"),
                                        i005_validTo("20171112"),
                                        i005_sunday(null, null),
                                        i005_monday("080200", "183200"),
                                        i005_tuesday(null, null),
                                        i005_wednesday("080400", "183400"),
                                        i005_thursday(null, null),
                                        i005_friday("080600", "183600"),
                                        i005_saturday(null, null))
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                locationBase1(),
                                exception(
                                        validFrom("2017-10-11"),
                                        validTo("2017-11-12"),
                                        null,
                                        monday("08:02", "18:32"),
                                        null,
                                        wednesday("08:04", "18:34"),
                                        null,
                                        friday("08:06", "18:36"),
                                        null)
                        )
                )
        );
    }

    @Test
    public void whenNoneOfTheTimesAreSetForAllDaysOfAnExceptionTheExceptionIsPresentButTheDaysAreNotSet() {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                siteBase1(),
                                i005_exception(
                                        i005_validFrom("20171011"),
                                        i005_validTo("20171112"),
                                        i005_sunday(null, null),
                                        i005_monday(null, null),
                                        i005_tuesday(null, null),
                                        i005_wednesday(null, null),
                                        i005_thursday(null, null),
                                        i005_friday(null, null),
                                        i005_saturday(null, null))
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                locationBase1(),
                                exception(
                                        validFrom("2017-10-11"),
                                        validTo("2017-11-12"),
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
    }

    @Test
    public void baseWithSomeMissingDailySchedules() {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                i005_base(
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        i005_saturday("060700", "163700")),
                                NO_EXCEPTION_FOR_SITE
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                base(
                                        null,
                                        null,
                                        null,
                                        null,
                                        null,
                                        null,
                                        saturday("06:07", "16:37")),
                                NO_EXCEPTION_FOR_LOCATION
                        )
                )
        );
    }

    @Test
    public void baseWithAllMissingDailySchedules() {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                i005_base(
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE),
                                NO_EXCEPTION_FOR_SITE
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                NO_BASE_FOR_LOCATION,
                                NO_EXCEPTION_FOR_LOCATION
                        )
                )
        );
    }

    @Test
    public void tradingHoursExceptionWithSomeMissingDays() {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                siteBase1(),
                                i005_exception(
                                        i005_validFrom("20171011"),
                                        i005_validTo("20171112"),
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        i005_friday("080600", "183600"),
                                        NO_DAILY_SCHEDULE)
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                locationBase1(),
                                exception(
                                        validFrom("2017-10-11"),
                                        validTo("2017-11-12"),
                                        null,
                                        null,
                                        null,
                                        null,
                                        null,
                                        friday("08:06", "18:36"),
                                        null)
                        )
                )
        );
    }


    @Test
    public void tradingHoursExceptionWithAllMissingDays() {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                siteBase1(),
                                i005_exception(
                                        i005_validFrom("20171011"),
                                        i005_validTo("20171112"),
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE,
                                        NO_DAILY_SCHEDULE)
                        )
                )
        );

        whenMessageParsedSuccessfully();

        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                locationBase1(),
                                NO_EXCEPTION_FOR_LOCATION
                        )
                )
        );
    }

    private void given(I005Message i005Message) {
        message = i005Message;
    }

    private void whenMessageParsedSuccessfully() {
        doNothing().when(i005MessageValidator).validateMessage(message);
        when(i005MessageValidator.isValidSite(any(Site.class))).thenReturn(true);

        result = i005MessageParser.parse(message);
    }

    private void whenParsingButSite1IsInvalid() {
        doNothing().when(i005MessageValidator).validateMessage(message);
        doReturn(false).when(i005MessageValidator).isValidSite(message.getPayload().getSite().get(0));
        doReturn(true).when(i005MessageValidator).isValidSite(message.getPayload().getSite().get(1));

        result = i005MessageParser.parse(message);
    }

    private void whenParsingButSite1HasParsingException() {
        doNothing().when(i005MessageValidator).validateMessage(message);
        when(i005MessageValidator.isValidSite(any(Site.class))).thenReturn(true);


        message.getPayload().setSite(asList(mockSite, message.getPayload().getSite().get(1)));
        when(mockSite.getGoodsReceipt()).thenThrow(new NullPointerException("test"));

        result = i005MessageParser.parse(message);
    }

    private void whenMessageValidationErrorOccursDuringParsing() {
        doThrow(new MessageValidationException("Test")).when(i005MessageValidator).validateMessage(message);

        result = i005MessageParser.parse(message);
    }

    private void expected(LocationTimes... expectedLocationTimes) {
        assertEquals(asList(expectedLocationTimes), result);
    }

    private void givenDefaultSiteWith(GoodsReceipt base, TradingHoursExceptionKafka... exceptions) {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                base,
                                exceptions
                        )
                )
        );
    }

    private void givenTwoDefaultSitesWith(GoodsReceipt base1, TradingHoursExceptionKafka exception1, GoodsReceipt base2, TradingHoursExceptionKafka exception2) {
        given(
                i005_message(
                        i005_createdAt(MESSAGE_CREATED_AT),
                        i005_messageId(MESSAGE_ID),
                        i005_site(
                                SITE_1_ID,
                                base1,
                                exception1
                        ),
                        i005_site(
                                SITE_2_ID,
                                base2,
                                exception2
                        )
                )
        );
    }

    private void expectedDefaultLocationWith(WeeklySchedule base, WeeklyScheduleExceptionLocation... exceptions) {
        expectedDefaultLocationAs(SITE_1_ID_PARSED, base, exceptions);
    }

    private void expectedDefaultLocationAs(String locationId, WeeklySchedule base, WeeklyScheduleExceptionLocation... exceptions) {
        expected(
                locationTimes(
                        locationId,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                base,
                                exceptions
                        )
                )
        );
    }

    private void expectedTwoDefaultLocationsWith(WeeklySchedule base1, WeeklyScheduleExceptionLocation exception1, WeeklySchedule base2, WeeklyScheduleExceptionLocation exception2) {
        expected(
                locationTimes(
                        SITE_1_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                base1,
                                exception1
                        )
                ),
                locationTimes(
                        SITE_2_ID_PARSED,
                        tradingHours(
                                lastUpdatedSource(MESSAGE_CREATED_AT_PARSED),
                                MESSAGE_ID,
                                base2,
                                exception2
                        )
                )
        );
    }

    private GoodsReceipt siteBase1() {
        return i005_base(
                i005_sunday("060100", "163100"),
                i005_monday("060200", "163200"),
                i005_tuesday("060300", "163300"),
                i005_wednesday("060400", "163400"),
                i005_thursday("060500", "163500"),
                i005_friday("060600", "163600"),
                i005_saturday("060700", "163700"));
    }

    private GoodsReceipt siteBase2() {
        return i005_base(
                i005_sunday("070100", "173100"),
                i005_monday("070200", "173200"),
                i005_tuesday("070300", "173300"),
                i005_wednesday("070400", "173400"),
                i005_thursday("070500", "173500"),
                i005_friday("070600", "173600"),
                i005_saturday("070700", "173700"));
    }

    private TradingHoursExceptionKafka siteException1() {
        return i005_exception(
                i005_validFrom("20171011"),
                i005_validTo("20171112"),
                i005_sunday("080100", "183100"),
                i005_monday("080200", "183200"),
                i005_tuesday("080300", "183300"),
                i005_wednesday("080400", "183400"),
                i005_thursday("080500", "183500"),
                i005_friday("080600", "183600"),
                i005_saturday("080700", "183700"));
    }

    private TradingHoursExceptionKafka siteException2() {
        return i005_exception(
                i005_validFrom("20171012"),
                i005_validTo("20171113"),
                i005_sunday("090100", "193100"),
                i005_monday("090200", "193200"),
                i005_tuesday("090300", "193300"),
                i005_wednesday("090400", "193400"),
                i005_thursday("090500", "193500"),
                i005_friday("090600", "193600"),
                i005_saturday("090700", "193700"));
    }

    private WeeklySchedule locationBase1() {
        return base(
                sunday("06:01", "16:31"),
                monday("06:02", "16:32"),
                tuesday("06:03", "16:33"),
                wednesday("06:04", "16:34"),
                thursday("06:05", "16:35"),
                friday("06:06", "16:36"),
                saturday("06:07", "16:37"));
    }

    private WeeklySchedule locationBase2() {
        return base(
                sunday("07:01", "17:31"),
                monday("07:02", "17:32"),
                tuesday("07:03", "17:33"),
                wednesday("07:04", "17:34"),
                thursday("07:05", "17:35"),
                friday("07:06", "17:36"),
                saturday("07:07", "17:37"));
    }

    private WeeklyScheduleExceptionLocation locationException1() {
        return exception(
                validFrom("2017-10-11"),
                validTo("2017-11-12"),
                sunday("08:01", "18:31"),
                monday("08:02", "18:32"),
                tuesday("08:03", "18:33"),
                wednesday("08:04", "18:34"),
                thursday("08:05", "18:35"),
                friday("08:06", "18:36"),
                saturday("08:07", "18:37"));
    }

    private WeeklyScheduleExceptionLocation locationException2() {
        return exception(
                validFrom("2017-10-12"),
                validTo("2017-11-13"),
                sunday("09:01", "19:31"),
                monday("09:02", "19:32"),
                tuesday("09:03", "19:33"),
                wednesday("09:04", "19:34"),
                thursday("09:05", "19:35"),
                friday("09:06", "19:36"),
                saturday("09:07", "19:37"));
    }

}