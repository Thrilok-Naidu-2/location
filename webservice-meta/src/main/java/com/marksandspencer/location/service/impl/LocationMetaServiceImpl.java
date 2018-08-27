package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.DataIntegrityResult;
import com.marksandspencer.location.domain.projections.AdditionalDataMongo;
import com.marksandspencer.location.domain.projections.AdditionalDataSap;
import com.marksandspencer.location.helper.DataReconciliationHelper;
import com.marksandspencer.location.repository.LocationIntegrityDataRepository;
import com.marksandspencer.location.service.LocationMetaService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;


@Service
public class LocationMetaServiceImpl implements LocationMetaService {

	public static final String DATETIME_PATTERN = "dd.MM.yyyy HH:mm:ss";


	private final LocationIntegrityDataRepository locationIntegrityDataRepository;

	private final Log logger = LogFactory.getLog(getClass());

	private volatile boolean isAsyncOperationInvoked = false;

	public LocationMetaServiceImpl(final LocationIntegrityDataRepository locationIntegrityDataRepository) {
		this.locationIntegrityDataRepository = locationIntegrityDataRepository;
	}

	@Override
	public DataIntegrityResult getLocationIntegrityDataForDateRange(final String fromDate, final String toDate) {
		Instant startTime = DataReconciliationHelper.getInstantForDateTime(fromDate, DATETIME_PATTERN);
		Instant endTime = DataReconciliationHelper.getInstantForDateTime(toDate, DATETIME_PATTERN);
		return locationIntegrityDataRepository.findDataIntegrityResultByStartTimeAndEndTime(startTime, endTime);
	}

	@Override
	public AdditionalDataSap getAdditionalDataInSap(String fromDate, String toDate) {
        Instant startTime = DataReconciliationHelper.getInstantForDateTime(fromDate, DATETIME_PATTERN);
        Instant endTime = DataReconciliationHelper.getInstantForDateTime(toDate, DATETIME_PATTERN);
		AdditionalDataSap data = locationIntegrityDataRepository.findByStartTimeAndEndTime(startTime, endTime, AdditionalDataSap.class);
		return data;
	}

    @Override
    public AdditionalDataMongo getAdditionalDataInMongo(String fromDate, String toDate) {
        Instant startTime = DataReconciliationHelper.getInstantForDateTime(fromDate, DATETIME_PATTERN);
        Instant endTime = DataReconciliationHelper.getInstantForDateTime(toDate, DATETIME_PATTERN);
        AdditionalDataMongo data = locationIntegrityDataRepository.findByStartTimeAndEndTime(startTime, endTime, AdditionalDataMongo.class);
        return data;
    }

}

