package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.DataIntegrityResult;
import com.marksandspencer.location.domain.projections.AdditionalDataMongo;
import com.marksandspencer.location.domain.projections.AdditionalDataSap;
import com.marksandspencer.location.service.LocationMetaService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/meta", produces = {"application/json"})
public class LocationMetaController {

	private final LocationMetaService locationMetaService;

	LocationMetaController(final LocationMetaService locationMetaService) {
		this.locationMetaService = locationMetaService;
	}

	@ApiImplicitParams( {
			@ApiImplicitParam(name = "startTime", dataType = "date-time", paramType = "query",
					value = "Date format is expected dd.mm.yyyy HH:mm:ss"),
			@ApiImplicitParam(name = "endTime", dataType = "date-time", paramType = "query",
					value = "Date format is expected dd.mm.yyyy HH:mm:ss")})
	@RequestMapping(value = "/v1/data/integrity", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<DataIntegrityResult> getLocationIntegrityDataListForDateRange(
			@RequestParam(required = true, value = "startTime", defaultValue = "") final String startTime,
			@RequestParam(required = true, value = "endTime", defaultValue = "") final String endTime) {
		DataIntegrityResult result = null;
		result = locationMetaService.getLocationIntegrityDataForDateRange(startTime, endTime);
		return new ResponseEntity(result, HttpStatus.OK);
	}

	@ApiImplicitParams( {
			@ApiImplicitParam(name = "startTime", dataType = "date-time", paramType = "query",
					value = "Date format is expected dd.mm.yyyy HH:mm:ss"),
			@ApiImplicitParam(name = "endTime", dataType = "date-time", paramType = "query",
					value = "Date format is expected dd.mm.yyyy HH:mm:ss")})
	@RequestMapping(value = "/v1/data/integrity/reconciliationDataSap", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<AdditionalDataSap> getAdditionalSapDataForDateRange(
			@RequestParam(required = true, value = "startTime", defaultValue = "") final String startTime,
			@RequestParam(required = true, value = "endTime", defaultValue = "") final String endTime) {
		AdditionalDataSap result = null;
		result = locationMetaService.getAdditionalDataInSap(startTime, endTime);
		return new ResponseEntity(result, HttpStatus.OK);
	}

	@ApiImplicitParams( {
			@ApiImplicitParam(name = "startTime", dataType = "date-time", paramType = "query",
					value = "Date format is expected dd.mm.yyyy HH:mm:ss"),
			@ApiImplicitParam(name = "endTime", dataType = "date-time", paramType = "query",
					value = "Date format is expected dd.mm.yyyy HH:mm:ss")})
	@RequestMapping(value = "/v1/data/integrity/reconciliationDataMongo", method = RequestMethod.GET, produces = "application/json")
	public ResponseEntity<AdditionalDataMongo> getAdditionalMongoDataForDateRange(
			@RequestParam(required = true, value = "startTime", defaultValue = "") final String startTime,
			@RequestParam(required = true, value = "endTime", defaultValue = "") final String endTime) {
		AdditionalDataMongo result = null;
		result = locationMetaService.getAdditionalDataInMongo(startTime, endTime);
		return new ResponseEntity(result, HttpStatus.OK);
	}

}