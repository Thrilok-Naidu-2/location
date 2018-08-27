package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.DataIntegrityResult;
import com.marksandspencer.location.domain.projections.AdditionalDataMongo;
import com.marksandspencer.location.domain.projections.AdditionalDataSap;
import com.marksandspencer.location.exception.ValidationException;
import com.marksandspencer.location.helper.DataReconciliationHelper;
import com.marksandspencer.location.repository.LocationIntegrityDataRepository;
import com.marksandspencer.location.service.LocationMetaService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.format.DateTimeParseException;


@Service
public class LocationMetaServiceImpl implements LocationMetaService {

	public static final String DATETIME_PATTERN = "dd.MM.yyyy HH:mm:ss";

	public static final String INVALID_DATE_TIME_MESSAGE = " Invalid date-time format, accepts in dd.mm.yyyy HH:mm:ss format";


	private final LocationIntegrityDataRepository locationIntegrityDataRepository;

	private final Log logger = LogFactory.getLog(getClass());

	private volatile boolean isAsyncOperationInvoked = false;

	public LocationMetaServiceImpl(final LocationIntegrityDataRepository locationIntegrityDataRepository) {
		this.locationIntegrityDataRepository = locationIntegrityDataRepository;
	}

	@Override
	public DataIntegrityResult getLocationIntegrityDataForDateRange(final String fromDate, final String toDate) {

        Instant startTime = convertDateTimeToInstant(fromDate);
        Instant endTime = convertDateTimeToInstant(toDate);

		return locationIntegrityDataRepository.findDataIntegrityResultByStartTimeAndEndTime(startTime, endTime);
	}

	@Override
	public AdditionalDataSap getAdditionalDataInSap(String fromDate, String toDate) {

        Instant startTime = convertDateTimeToInstant(fromDate);
        Instant endTime = convertDateTimeToInstant(toDate);
		AdditionalDataSap data = locationIntegrityDataRepository.findByStartTimeAndEndTime(startTime, endTime, AdditionalDataSap.class);
		return data;
	}

    @Override
    public AdditionalDataMongo getAdditionalDataInMongo(String fromDate, String toDate) {
        Instant startTime = convertDateTimeToInstant(fromDate);
        Instant endTime = convertDateTimeToInstant(toDate);
        AdditionalDataMongo data = locationIntegrityDataRepository.findByStartTimeAndEndTime(startTime, endTime, AdditionalDataMongo.class);
        return data;
    }


    private Instant convertDateTimeToInstant(String dateTime) {
        Instant asInstant;
        try {
            asInstant = DataReconciliationHelper.getInstantForDateTime(dateTime, DATETIME_PATTERN);
        } catch (DateTimeParseException e) {
            throw new ValidationException(dateTime + INVALID_DATE_TIME_MESSAGE);
        }

        return asInstant;
    }


}

