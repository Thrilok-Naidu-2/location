package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.LocationIntegrityData;
import com.marksandspencer.location.domain.response.LocationCountResponse;
import org.springframework.scheduling.annotation.AsyncResult;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;

public interface LocationMetaService {

	LocationCountResponse getLocationsCount();

	/**
	 * This method will return LocationIntegrityData after running reconciliation.
	 * @param fromdate accepts date in dd-mm-yyyy, throws ParseException
	 * @param todate accepts date in dd-mm-yyyy, throws ParseException
	 * @param file multipart file, throws IOException
	 * */
	LocationIntegrityData reconcileLocationData(String fromdate, String todate, MultipartFile file) throws IOException, ParseException;

	/**
	 * This method will return LocationIntegrityData by searching with criteria.
	 * @param fromdate accepts date in dd-mm-yyyy, throws ParseException
	 * @param todate accepts date in dd-mm-yyyy, throws ParseException
	 * */
	LocationIntegrityData getLocationIntegrityDataForDateRange(String fromdate, String todate);

	/**
	 * This method will run the reconciliation process asynchronously using ExecutorService.
	 * @param locationIntegrityData with fromDate and toDate
	 * @param multipartFile multipart file
	 * */
	AsyncResult<LocationIntegrityData> startDataIntegrityCheckAsync(LocationIntegrityData locationIntegrityData, MultipartFile multipartFile);

	boolean isAsyncOperationInvoked();
}
