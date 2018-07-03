package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.LocationIntegrityData;
import com.marksandspencer.location.domain.response.LocationCountResponse;
import com.marksandspencer.location.exception.ValidationException;
import com.marksandspencer.location.service.LocationMetaService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.ParseException;

@RestController
@RequestMapping(value = "/api/meta", produces = {"application/json"})
public class LocationMetaController {

	private final LocationMetaService locationMetaService;

	LocationMetaController(final LocationMetaService locationMetaService) {
		this.locationMetaService = locationMetaService;
	}

	/**
	 * Get Location count.
	 * @return {@link LocationCountResponse}
	 */
	@RequestMapping(value = "/v1/count", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<LocationCountResponse> getLocationsCount() {
		final LocationCountResponse result = locationMetaService.getLocationsCount();
		return new ResponseEntity(result, HttpStatus.OK);
	}

	@ApiImplicitParams( {
			@ApiImplicitParam(name = "fromDate", dataType = "date", paramType = "query",
					value = "Date format is expected dd-mm-yyyy"),
			@ApiImplicitParam(name = "toDate", dataType = "date", paramType = "query",
					value = "Date format is expected dd-mm-yyyy")})
	@RequestMapping(value = "/v1/data/integrity", method = RequestMethod.POST, produces = "application/json")
	public ResponseEntity<LocationIntegrityData> getDataIntegrityStatusForLocationIds(
			@RequestParam(required = true, value = "fromDate", defaultValue = "") final String fromDate,
			@RequestParam(required = true, value = "toDate", defaultValue = "") final String toDate,
			@RequestParam(required = true) MultipartFile file) {
		LocationIntegrityData result = null;
		try {

			result = locationMetaService.reconcileLocationData(fromDate, toDate, file);
		} catch (IOException e) {
			throw new ValidationException("Unable to read file Contents" + e.getMessage());
		} catch (ParseException e) {
			throw new ValidationException("Unable to parse date " + e.getMessage());
		}
		return new ResponseEntity(result, HttpStatus.OK);
	}

	@ApiImplicitParams( {
			@ApiImplicitParam(name = "fromDate", dataType = "date", paramType = "query",
					value = "Date format is expected dd-mm-yyyy"),
			@ApiImplicitParam(name = "toDate", dataType = "date", paramType = "query",
					value = "Date format is expected dd-mm-yyyy")})
	@RequestMapping(value = "/v1/data/integrity", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<LocationIntegrityData> getLocationIntegrityDataListForDateRange(
			@RequestParam(required = true, value = "fromDate", defaultValue = "") final String fromDate,
			@RequestParam(required = true, value = "toDate", defaultValue = "") final String toDate) {
		LocationIntegrityData result = null;
		result = locationMetaService.getLocationIntegrityDataForDateRange(fromDate, toDate);
		return new ResponseEntity(result, HttpStatus.OK);
	}
}