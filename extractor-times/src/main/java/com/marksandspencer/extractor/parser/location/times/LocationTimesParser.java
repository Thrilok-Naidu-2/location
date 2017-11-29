package com.marksandspencer.extractor.parser.location.times;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.kafka.location.times.GoodsReceipt;
import com.marksandspencer.extractor.domain.kafka.location.times.TimeRange;
import com.marksandspencer.extractor.domain.kafka.location.times.TradingHoursException;
import com.marksandspencer.extractor.domain.kafka.location.times.Validity;
import com.marksandspencer.extractor.domain.persistence.location.times.LocationTimes;
import com.marksandspencer.extractor.domain.persistence.location.times.OperationalTimesSchedule;
import com.marksandspencer.extractor.domain.persistence.location.times.ScheduleTimes;
import com.marksandspencer.extractor.domain.persistence.location.times.WeeklySchedule;
import com.marksandspencer.extractor.domain.persistence.location.times.WeeklyScheduleException;
import com.marksandspencer.helper.datetime.DateParserUtils;
import com.marksandspencer.helper.datetime.LocalTimeUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.marksandspencer.helper.datetime.DateParserUtils.formatDate;
import static java.util.Collections.emptyList;
import static org.springframework.util.Assert.notNull;

@Component
public class LocationTimesParser {

	private final Logger logger = LoggerFactory.getLogger(getClass());

	private static final String MDC_KEY_SITE_ID = "siteId";

	public List<LocationTimes> parse(SiteCdf siteCdf) {
		notNull(siteCdf);

		validateMessage(siteCdf);

		Instant lastUpdated = retrieveLastUpdatedTimestamp(siteCdf.getHeader());

		List<SiteCdf.Site> sites = getSites(siteCdf);

		List<LocationTimes> locationTimesForAllLocations = sites.stream().filter(this::isValidSite).map(site -> parseLocationTimesForSite(site, lastUpdated)).filter(Objects::nonNull).collect(Collectors.toList());

		return locationTimesForAllLocations;
	}

	private List<SiteCdf.Site> getSites(SiteCdf siteCdf) {
		List<SiteCdf.Site> sites = siteCdf.getPayload().getSite();
		return sites != null ? sites : emptyList();
	}

	private LocationTimes parseLocationTimesForSite(SiteCdf.Site site, Instant lastUpdated) {
		try {
			String locationId = retrieveLocationId(site);

			MDC.put(MDC_KEY_SITE_ID, locationId);

			logger.info("Parsing location times for site.");

			OperationalTimesSchedule tradingHours = retrieveTradingHours(site);

			return new LocationTimes(locationId, tradingHours, lastUpdated);

		} catch (Exception exception) {
			logger.error("Could not parse location times for site.", exception);

			//Continue processing for other sites.
			return null;
		} finally {
			MDC.remove(MDC_KEY_SITE_ID);
		}
	}

	private OperationalTimesSchedule retrieveTradingHours(SiteCdf.Site site) {

		WeeklySchedule baseSchedule = retrieveBaseSchedule(site.getGoodsReceipt());

		Collection<WeeklyScheduleException> scheduleExceptions = retrieveScheduleExceptions(site.getTradingHoursExceptions());

		return new OperationalTimesSchedule(baseSchedule, scheduleExceptions);
	}

	private WeeklySchedule retrieveBaseSchedule(GoodsReceipt goodsReceipt) {
		if (goodsReceipt == null) {
			return null;
		}

		Validity validity = goodsReceipt.getValidity();

		WeeklySchedule weeklySchedule = retrieveWeeklySchedule(validity);

		return weeklySchedule;
	}

	private Collection<WeeklyScheduleException> retrieveScheduleExceptions(List<TradingHoursException> tradingHoursExceptions) {
		if (tradingHoursExceptions == null) {
			return null;
		}

		Collection<WeeklyScheduleException> scheduleExceptions = tradingHoursExceptions.stream().map(this::retrieveScheduleException).collect(Collectors.toList());

		return scheduleExceptions;
	}

	private WeeklySchedule retrieveWeeklySchedule(final Validity validity) {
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

		return new WeeklySchedule(sunday, monday, tuesday, wednesday, thursday, friday, saturday);
	}

	private ScheduleTimes retrieveScheduleTimes(TimeRange timeRange) {
		if (timeRange == null) {
			return null;
		}

		LocalTime from = parseLocalTime(timeRange.getMorningFrom());

		LocalTime to = parseLocalTime(timeRange.getNoon());

		return new ScheduleTimes(from, to);
	}

	private WeeklyScheduleException retrieveScheduleException(TradingHoursException tradingHoursException) {

		LocalDate validFrom = formatDate(tradingHoursException.getValidFromDate());

		LocalDate validTo = formatDate(tradingHoursException.getValidToDate());

		WeeklySchedule exceptionSchedule = retrieveWeeklySchedule(tradingHoursException.getValidity());

		return new WeeklyScheduleException(validFrom, validTo, exceptionSchedule);
	}

	private LocalTime parseLocalTime(String timeString) {
		try {
			return LocalTimeUtils.parseLocalTime(timeString);

		} catch (Exception exception) {
			logger.error("Could not parse string as local time: " + timeString, exception);
			return null;
		}
	}

	//TODO common location parser functionality
	private String retrieveLocationId(final SiteCdf.Site site) {
		final String intlLocNo2 = site.getIntLocNo2();
		final String intLocNo1 = site.getIntlLocNo1();
		final String intLocNoInd = site.getIntLocNoInd();
		return intLocNo1 + intlLocNo2 + intLocNoInd;
	}

	//TODO common location parser functionality
	private Instant retrieveLastUpdatedTimestamp(final SiteCdf.Header header) {
		if (header != null) {
			final String createdAt = header.getCreatedAt();
			if (createdAt != null) {
				return DateParserUtils.formatDateTime(createdAt);
			}
		}
		return null;
	}


	//TODO common parser functionality
	private void validateMessage(final SiteCdf siteCdf) {
		validateHeaderExists(siteCdf);
		validatePayloadExists(siteCdf);
	}

	//TODO common parser functionality
	private void validateHeaderExists(final SiteCdf siteCdf) {
		if (siteCdf.getHeader() == null) {
			throw new IllegalArgumentException("Header is null for I005 message.");
		}
	}

	//TODO common parser functionality
	private void validatePayloadExists(final SiteCdf siteCdf) {

		if (siteCdf.getPayload() == null) {
			throw new IllegalArgumentException("Payload is null for I005 message with header timestamp "
					+ (siteCdf.getHeader() != null ? siteCdf.getHeader().getCreatedAt() : null));
		}
	}

	//TODO common parser functionality
	private boolean isValidSite(final SiteCdf.Site site) {

		if (site.getIntlLocNo1() == null || site.getIntLocNo2() == null || site.getIntLocNoInd() == null || site.getIntlLocNo1().matches("^0*$")) {
			logger.error(
					"One or more mandatory parameters is missing/invalid in I005 Message. "
							+ " intlLocNo1 is " + site.getIntlLocNo1()
							+ " intlLocNo2 is " + site.getIntLocNo2()
							+ " intLocNoInd is " + site.getIntLocNoInd());
			return false;
		}
		return true;
	}
}
