package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.domain.response.MessageResponse;
import com.marksandspencer.location.service.LocationTimesService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/locations", produces = {"application/json"})
public class LocationTimesController {

	private final LocationTimesService locationTimesService;

	private final String locationsSchemaUrl = "/contract/raml/requests/details-locations-locationIds.schema.json";

	private final String sapSchemaUrl = "/contract/raml/requests/details-locations-sapSiteCodes.schema.json";

    public LocationTimesController(final LocationTimesService locationTimesService) {
        this.locationTimesService = locationTimesService;
    }

	/**
	 * Returns a locationTimes for the given location id.
	 *
	 * @param locationId the location id.
	 * @return {@link MessageResponse} containing locationTimes detail for the given location.
	 */
	@RequestMapping(value = "/v1/times/{locationId}", method = RequestMethod.GET, produces = {"application/json"})
	public ResponseEntity<LocationTimes> getLocationTimes(@PathVariable final String locationId) {
		final MessageResponse msg = new MessageResponse();
		return new ResponseEntity<LocationTimes>(locationTimesService.getLocationTimesById(locationId), HttpStatus.OK);
	}

}
