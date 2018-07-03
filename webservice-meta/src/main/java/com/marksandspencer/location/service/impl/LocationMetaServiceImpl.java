package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationIntegrityData;
import com.marksandspencer.location.domain.response.LocationCountResponse;
import com.marksandspencer.location.helper.DataReconciliationHelper;
import com.marksandspencer.location.repository.LocationIntegrityDataRepository;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.service.LocationMetaService;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

import static java.util.concurrent.Executors.newFixedThreadPool;

@Service
public class LocationMetaServiceImpl implements LocationMetaService {

	public static final String COMPLETED = "Completed";

	public static final String STARTED = "Started";

	private final LocationRepository locationRepository;

	private final LocationIntegrityDataRepository locationIntegrityDataRepository;

	private final Log logger = LogFactory.getLog(getClass());

	private volatile boolean isAsyncOperationInvoked = false;

	public LocationMetaServiceImpl(final LocationRepository locationRepository, final LocationIntegrityDataRepository locationIntegrityDataRepository) {
		this.locationRepository = locationRepository;
		this.locationIntegrityDataRepository = locationIntegrityDataRepository;
	}

	@Override
	public LocationCountResponse getLocationsCount() {
		return new LocationCountResponse(locationRepository.count());
	}

	/*
	* This method will read the Location Ids from CSV , compare the same with list retrieved data.
	* Then save the comparison results to separate collection
	* */
	@Override
	public LocationIntegrityData reconcileLocationData(final String fromDate, final String toDate, final MultipartFile multipartFile) throws ParseException, IOException {

		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate dateFrom = LocalDate.parse(fromDate, formatter);
		LocalDate dateTo = LocalDate.parse(toDate, formatter);
		logger.debug("reconcileLocationData for " + dateFrom + " - " + dateTo);
		LocationIntegrityData locationIntegrityData = locationIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo);
		if (locationIntegrityData != null) {
			logger.debug("locationIntegrityData already present in location admin document for " + dateFrom + " - " + dateTo);
			return locationIntegrityData;
		}
		locationIntegrityData = new LocationIntegrityData(dateFrom, dateTo, null, null, STARTED);
		locationIntegrityDataRepository.save(locationIntegrityData);
		startDataIntegrityCheckAsync(locationIntegrityData, multipartFile);
		return locationIntegrityData;
	}

	@Override
	public LocationIntegrityData getLocationIntegrityDataForDateRange(final String fromDate, final String toDate) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		LocalDate dateFrom = LocalDate.parse(fromDate, formatter);
		LocalDate dateTo = LocalDate.parse(toDate, formatter);
		return locationIntegrityDataRepository.findByFromDateAndToDate(dateFrom, dateTo);
	}

	@Async
	@Override
	public AsyncResult<LocationIntegrityData> startDataIntegrityCheckAsync(LocationIntegrityData locationIntegrityData, final MultipartFile multipartFile) {
		try {
			List<String> locationIds = new ArrayList<String>();
			List<String> presentInCsvNotInDb = new ArrayList<String>();
			List<String> presentInDbNotInCsv = new ArrayList<String>();

			final ExecutorService executor = newFixedThreadPool(10);
			executor.execute(() -> {
				try {
					isAsyncOperationInvoked = true;
					compareData(locationIntegrityData, multipartFile, locationIds, presentInCsvNotInDb, presentInDbNotInCsv);
				} catch (IOException e) {
					logger.error("exception occured while running comparison " + e.getMessage());
					locationIntegrityDataRepository.delete(locationIntegrityData);
					locationIntegrityData.setStatus(e.getMessage());
				}
			});

		} catch (Throwable throwable) {
			locationIntegrityDataRepository.delete(locationIntegrityData);
			locationIntegrityData.setStatus(throwable.getMessage());
			logger.error("exception occured while executing threads " + throwable.getMessage());
		}
		return new AsyncResult<LocationIntegrityData>(locationIntegrityData);
	}

	private void compareData(final LocationIntegrityData locationIntegrityData, final MultipartFile multipartFile, final List<String> locationIds, final List<String> presentInCsvNotInDb, final List<String> presentInDbNotInCsv) throws IOException {
		List<String> locationIdList = DataReconciliationHelper.getCSVContents(multipartFile);
		locationIdList.sort(null);
		Instant startDate  = locationIntegrityData.getFromDate().atStartOfDay().toInstant(ZoneOffset.UTC);
		Instant toDate  = locationIntegrityData.getToDate().atStartOfDay().toInstant(ZoneOffset.UTC);

		List<Location> locations = locationRepository.findLocationsForDateRange(startDate, toDate);

		locations.forEach(location -> {
			locationIds.add(location.getLocationId());
		});

		locationIds.sort(null);

		logger.debug(" db contents size " + locationIds.size());
		logger.debug(" csv contents size " + locationIdList.size());
		DataReconciliationHelper.compareSortedLists(
				locationIdList, locationIds,
				presentInCsvNotInDb, presentInDbNotInCsv);

		locationIntegrityData.setAdditionalLocationIdsInCSV(presentInCsvNotInDb);
		locationIntegrityData.setAdditionalLocationIdsInDB(presentInDbNotInCsv);

		logger.debug(" presentInCsvNotInDb contents size " + presentInCsvNotInDb.size());
		logger.debug(" presentInDbNotInCsv contents size " + presentInDbNotInCsv.size());

		locationIntegrityData.setStatus(COMPLETED);
		locationIntegrityDataRepository.save(locationIntegrityData);
	}

	@Override
	public boolean isAsyncOperationInvoked() {
		return isAsyncOperationInvoked;
	}
}

