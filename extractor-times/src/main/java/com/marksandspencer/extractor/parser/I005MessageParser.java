package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.GoodsReceipt;
import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.marksandspencer.extractor.domain.kafka.TimeRange;
import com.marksandspencer.extractor.domain.kafka.TradingHoursExceptionKafka;
import com.marksandspencer.extractor.domain.kafka.Validity;
import com.marksandspencer.extractor.domain.persistence.LocationTimes;
import com.marksandspencer.extractor.domain.persistence.OperationalTimesSchedule;
import com.marksandspencer.extractor.domain.persistence.ScheduleTimes;
import com.marksandspencer.extractor.domain.persistence.WeeklySchedule;
import com.marksandspencer.extractor.domain.persistence.WeeklyScheduleExceptionLocation;
import com.marksandspencer.utils.datetime.LocalTimeUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.datetime.DateParserUtils.formatDate;
import static java.util.Collections.emptyList;
import static java.util.stream.Collectors.toList;
import static org.springframework.util.Assert.notNull;

@Component
public class I005MessageParser {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private static final String MDC_KEY_SITE_ID = "siteId";

    private final I005MessageValidator i005MessageValidator;

    private final CommonUtils commonUtils;

    @Autowired
    public I005MessageParser(I005MessageValidator i005MessageValidator, CommonUtils commonUtils) {
        this.i005MessageValidator = i005MessageValidator;
        this.commonUtils = commonUtils;
    }

    public List<LocationTimes> parse(I005Message i005Message) {
        notNull(i005Message, "Message cannot be null.");

        i005MessageValidator.validateMessage(i005Message);

        Instant messageTimestamp = retrieveMessageTimestamp(i005Message);

        String messageId = retrieveMessageId(i005Message);

        List<I005Message.Site> sites = getSites(i005Message);

        List<LocationTimes> locationTimesForAllLocations = sites.stream().filter(i005MessageValidator::isValidSite).map(site -> parseLocationTimesForSite(site, messageTimestamp, messageId)).filter(Objects::nonNull).collect(toList());

        return locationTimesForAllLocations;
    }

    private List<I005Message.Site> getSites(I005Message i005Message) {
        List<I005Message.Site> sites = i005Message.getPayload().getSite();
        return sites != null ? sites : emptyList();
    }

    private LocationTimes parseLocationTimesForSite(I005Message.Site site, Instant messageTimestamp, String messageId) {
        try {
            String locationId = retrieveLocationId(site);

            MDC.put(MDC_KEY_SITE_ID, locationId);

            logger.debug("Parsing location times for site.");

            OperationalTimesSchedule tradingHours = retrieveTradingHours(site, messageTimestamp, messageId);

            return new LocationTimes(locationId, tradingHours);

        } catch (Exception exception) {
            logger.error("Could not parse location times for site.", exception);

            //Continue processing for other sites.
            return null;
        } finally {
            MDC.remove(MDC_KEY_SITE_ID);
        }
    }

    private OperationalTimesSchedule retrieveTradingHours(I005Message.Site site, Instant messageTimestamp, String messageId) {

        WeeklySchedule baseSchedule = retrieveBaseSchedule(site.getGoodsReceipt());

        List<WeeklyScheduleExceptionLocation> scheduleExceptions = retrieveScheduleExceptions(site.getTradingHoursExceptions());

        OperationalTimesSchedule operationalTimesSchedule = new OperationalTimesSchedule(messageTimestamp, messageId, baseSchedule, asNoNullsList(scheduleExceptions));

        operationalTimesSchedule.setLastUpdated(Instant.now());

        return operationalTimesSchedule;
    }

    private WeeklySchedule retrieveBaseSchedule(GoodsReceipt goodsReceipt) {
        if (goodsReceipt == null) {
            return null;
        }

        Validity validity = goodsReceipt.getValidity();

        WeeklySchedule weeklySchedule = retrieveWeeklySchedule(validity);

        return weeklySchedule;
    }

    private List<WeeklyScheduleExceptionLocation> retrieveScheduleExceptions(List<TradingHoursExceptionKafka> tradingHoursExceptionKafkas) {
        if (tradingHoursExceptionKafkas == null) {
            return Collections.emptyList();
        }

        List<WeeklyScheduleExceptionLocation> scheduleExceptions = tradingHoursExceptionKafkas.stream().map(this::retrieveScheduleException).collect(toList());

        return scheduleExceptions;
    }

    private WeeklySchedule retrieveWeeklySchedule(Validity validity) {
        if (validity == null) {
            return null;
        }

        ScheduleTimes sunday = retrieveScheduleTimes(validity.getSunday());

        ScheduleTimes monday = retrieveScheduleTimes(validity.getMonday());

        ScheduleTimes tuesday = retrieveScheduleTimes(validity.getTuesday());

        ScheduleTimes wednesday = retrieveScheduleTimes(validity.getWednesday());

        ScheduleTimes thursday = retrieveScheduleTimes(validity.getThursday());

        ScheduleTimes friday = retrieveScheduleTimes(validity.getFriday());

        ScheduleTimes saturday = retrieveScheduleTimes(validity.getSaturday());

        return isAnyScheduleSet(sunday, monday, tuesday, wednesday, thursday, friday, saturday) ? new WeeklySchedule(sunday, monday, tuesday, wednesday, thursday, friday, saturday) : null;
    }

    private WeeklySchedule retrieveWeeklyScheduleWithOptionalDays(Validity validity) {
        WeeklySchedule weeklySchedule = retrieveWeeklySchedule(validity);

        if (weeklySchedule == null) {
            return null;
        }

        if (isNotSet(weeklySchedule.getSunday())) {
            weeklySchedule.setSunday(null);
        }

        if (isNotSet(weeklySchedule.getMonday())) {
            weeklySchedule.setMonday(null);
        }

        if (isNotSet(weeklySchedule.getTuesday())) {
            weeklySchedule.setTuesday(null);
        }

        if (isNotSet(weeklySchedule.getWednesday())) {
            weeklySchedule.setWednesday(null);
        }

        if (isNotSet(weeklySchedule.getThursday())) {
            weeklySchedule.setThursday(null);
        }

        if (isNotSet(weeklySchedule.getFriday())) {
            weeklySchedule.setFriday(null);
        }

        if (isNotSet(weeklySchedule.getSaturday())) {
            weeklySchedule.setSaturday(null);
        }

        return weeklySchedule;
    }

    private boolean isNotSet(ScheduleTimes scheduleTimes) {
        return scheduleTimes == null || (scheduleTimes.getStart() == null && scheduleTimes.getEnd() == null);
    }

    private boolean isAnyScheduleSet(ScheduleTimes... days) {
        return Arrays.stream(days).anyMatch(Objects::nonNull);
    }

    private ScheduleTimes retrieveScheduleTimes(TimeRange timeRange) {
        if (timeRange == null) {
            return null;
        }

        LocalTime from = parseLocalTime(timeRange.getMorningFrom());

        LocalTime to = parseLocalTime(timeRange.getNoon());

        return new ScheduleTimes(from, to);
    }

    private WeeklyScheduleExceptionLocation retrieveScheduleException(TradingHoursExceptionKafka tradingHoursExceptionKafka) {

        LocalDate validFrom = parseLocalDate(tradingHoursExceptionKafka.getValidFromDate());

        LocalDate validTo = parseLocalDate(tradingHoursExceptionKafka.getValidToDate());

        WeeklySchedule exceptionSchedule = retrieveWeeklyScheduleWithOptionalDays(tradingHoursExceptionKafka.getValidity());

        return isAnyValidExceptionDataSet(validFrom, validTo, exceptionSchedule) ? new WeeklyScheduleExceptionLocation(validFrom, validTo, exceptionSchedule) : null;
    }

    private boolean isAnyValidExceptionDataSet(LocalDate validFrom, LocalDate validTo, WeeklySchedule exceptionSchedule) {
        return isValidException(validFrom, validTo) && hasAnyExceptionTimeSet(validFrom, validTo, exceptionSchedule);
    }

    private boolean isValidException(LocalDate validFrom, LocalDate validTo) {
        boolean hasValidDates = validFrom != null && validTo != null;

        if (!hasValidDates) {
            logger.warn("There is no valid validFrom: {} and/or validTo: {} value set for trading hours exception.", validFrom, validTo);
        }

        return hasValidDates;
    }

    private boolean hasAnyExceptionTimeSet(LocalDate validFrom, LocalDate validTo, WeeklySchedule exceptionSchedule) {
        boolean hasAnyExceptionTimeSet = exceptionSchedule != null;

        if (!hasAnyExceptionTimeSet) {
            logger.warn("There is no time set for trading hours exception for period validFrom: {} validTo: {}.", validFrom, validTo);
        }

        return hasAnyExceptionTimeSet;
    }

    private LocalTime parseLocalTime(String timeString) {
        if (timeString == null) {
            return null;
        }

        if (StringUtils.isBlank(timeString)) {
            logger.warn("Blank local time has been received.");
            return null;
        }

        try {
            return LocalTimeUtils.parseLocalTime(timeString);

        } catch (Exception exception) {
            logger.error("Could not parse string as local time: " + timeString, exception);
            //Not to fail fast, but continue processing other times for the same site
            return null;
        }
    }

    private LocalDate parseLocalDate(String dateString) {
        if (dateString == null) {
            return null;
        }

        if (StringUtils.isBlank(dateString)) {
            logger.warn("Blank local date has been received.");
            return null;
        }

        return formatDate(dateString);
    }

    private static <T> List<T> asNoNullsList(List<T> elements) {
        if (elements == null) {
            return null;
        }

        List<T> list = elements.stream().filter(Objects::nonNull).collect(Collectors.toList());

        return list.size() != 0 ? list : null;
    }

    /**
     * Note: Common logic between different extractors.
     */
    private String retrieveLocationId(I005Message.Site site) {
        String intlLocNo2 = site.getIntLocNo2();
        String intLocNo1 = site.getIntlLocNo1();
        String intLocNoInd = site.getIntLocNoInd();
        return intLocNo1 + intlLocNo2 + intLocNoInd;
    }

    /**
     * Note: Common logic between different extractors.
     */
    private Instant retrieveMessageTimestamp(I005Message i005Message) {
        I005Message.Header header = i005Message.getHeader();
        String createdAt = header != null ? header.getCreatedAt() : null;

        return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedTimestamp", Instant.class);
    }

    /**
     * Note: Common logic between different extractors.
     */
    private String retrieveMessageId(I005Message i005Message) {
        I005Message.Header header = i005Message.getHeader();
        String messageId = header != null ? header.getMessageId() : null;

        return (String) commonUtils.requiredFieldConversion(messageId, "MessageId");
    }

}
