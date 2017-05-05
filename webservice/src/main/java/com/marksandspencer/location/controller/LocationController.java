package com.marksandspencer.location.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.github.fge.jsonschema.main.JsonValidator;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationIds;
import com.marksandspencer.location.domain.LocationList;
import com.marksandspencer.location.domain.LocationsList;
import com.marksandspencer.location.domain.response.MessageResponse;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.service.LocationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ExceptionHandler;

import javax.validation.Valid;
import java.io.IOException;
import java.net.URL;

@RestController
@RequestMapping(value = "/api/locations", produces = {"application/json", "application/xml"})
public class LocationController {

	private final LocationService locationService;

	private final String schemaUrl = "/contract/raml/details-locations-locationIds.schema.json";

    public LocationController(final LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * Get {@link LocationList} with optional sorting.
     * @param sortBy is the attribute to sort list on.
     * @param sortOrder order in which to sort .i.e asc or dsc.
     * @return {@link LocationList}
     */
	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
	public ResponseEntity<LocationList> getAllLocations(@RequestParam(value = "siteRegex", required = false) final String siteRegex,
														@RequestParam(value = "sortBy", required = false ) final String sortBy,
														@RequestParam(value = "sortOrder", required = false ) final String sortOrder ) {
        return new ResponseEntity<>(new LocationList(locationService.getLocationListing(siteRegex, sortBy, sortOrder)), HttpStatus.OK);
	}

    /**
     * Get {@link Location} based on LocationId.
     * @param locationId LocationId of location.
     * @return {@link Location}
     */
	@RequestMapping(value = "/v1/{locationId}", method = RequestMethod.GET)
	public ResponseEntity<Location> getLocationByLocationId(@PathVariable final String locationId) {
		return new ResponseEntity<>(locationService.getLocationById(locationId), HttpStatus.OK);
	}

    /**
     * Find the {@link Location} based on locationId AND locationName criteria.
     * @param locationId is the location's Id.
     * @param locationName is the location name.
     * @return {@link Location}
     */
    @RequestMapping(value = "/v1/idAndName/{locationId}/{locationName}", method = RequestMethod.GET)
    public ResponseEntity<Location> getLocationByLocationIdAndSite(@PathVariable final String locationId, @PathVariable final String locationName) {
        return new ResponseEntity<>(locationService.findByLocationIdAndLocationName(locationId, locationName), HttpStatus.OK);
    }

    /**
     * Find the {@link Location} based on locationId OR locationName criteria.
     * @param locationId is the location's Id.
     * @param locationName is the location name.
     * @return {@link Location}
     */
    @RequestMapping(value = "/v1/idOrName/{locationId}/{locationName}", method = RequestMethod.GET)
    public ResponseEntity<Location> getLocationByLocationIdOrSite(@PathVariable final String locationId, @PathVariable final String locationName) {
        return new ResponseEntity<>(locationService.findByLocationIdOrLocationName(locationId, locationName), HttpStatus.OK);
    }

	/**
	 * This controller method is to post a new service into the database.  It checks the json against our contracted json.
	 * @param location attempted json of a new service.
	 * @return A success or failure message.
	 */
	@RequestMapping(value = "/v1/{locationId}", method = RequestMethod.PUT, consumes = {"application/json", "application/xml"})
	public ResponseEntity<MessageResponse> addLocation(@PathVariable final String locationId, @Valid @RequestBody final Location location) {
		final MessageResponse msg = new MessageResponse();
		try {
			final ProcessingReport report = getJsonValidationReport(location, LocationService.class.getResource("/contract/raml/put-locations-locationId.schema.json"));
			if (report.isSuccess()) {
				locationService.addLocation(location);
				msg.setMessage("Successful Addition");
				return new ResponseEntity<MessageResponse>(msg, HttpStatus.CREATED);
			} else {
				msg.setMessage(report.toString());
				return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
			}
		} catch (final IOException ex) {
        	msg.setMessage("Unable to load json schema");
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
		}
	}

    /**
     * Update Location with location details provided.
     * @param locationId the id of the location.
     * @param location the updated location.
     * @return {@link MessageResponse} containing a success or failure message.
     */
	@RequestMapping(value = "/v1/{locationId}", method = RequestMethod.POST , consumes = {"application/json", "application/xml"})
	public ResponseEntity<MessageResponse> update(@PathVariable final String locationId, @Valid @RequestBody final Location location) {
		final MessageResponse msg = new MessageResponse();
		try {
			final ProcessingReport report = getJsonValidationReport(location, LocationService.class.getResource("/contract/raml/post-locations-locationId.schema.json"));
			if (report.isSuccess()) {
				locationService.updateLocation(location);
				msg.setMessage("Successfully updated Location");
				return new ResponseEntity<>(msg, HttpStatus.OK);
			} else {
				msg.setMessage(report.toString());
				return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
			}
		} catch (IOException e) {
			msg.setMessage("Unable to load json schema");
			return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
		}
	}

    /**
     * Delete a location using the locationId provided.
     * @param locationId the id of the location.
     * @return {@link MessageResponse} containing a success or failure message.
     */
	@RequestMapping(value = "/v1/{locationId}", method = RequestMethod.DELETE )
	public ResponseEntity<MessageResponse> delete(@PathVariable final String locationId) {
		final MessageResponse msg = new MessageResponse();
		if (locationService.existsByLocationId(locationId)) {
			locationService.deleteByLocationId(locationId);
			msg.setMessage("Service has been successfully deleted");
			return new ResponseEntity<>(msg, HttpStatus.OK);
		} else {
			msg.setMessage("Unable to find the given Location Id for deletion:" + locationId);
			return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
		}
	}

	/**
	 * Returns a list of the given locations.
	 *
	 * @param locationIds the location ids.
	 * @return {@link MessageResponse} containing locations detail for the given location.
	 */

	@RequestMapping(value = "/v1/details", method = RequestMethod.POST , consumes = {"application/json", "application/xml"})
	public ResponseEntity getLocations(@Valid @RequestBody final LocationIds locationIds) {
		final MessageResponse msg = new MessageResponse();

		try {
			final ProcessingReport report = getJsonValidationReport(locationIds);
			if (report.isSuccess()) {
				return new ResponseEntity<>(new LocationsList(locationService.getLocationById(locationIds.getLocationId())), HttpStatus.OK);
			} else {
				msg.setMessage(report.toString());
				return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
			}

		} catch (IOException e) {
			msg.setMessage("Unable to load json schema");
			return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
		}
	}

	private ProcessingReport getJsonValidationReport(final Object location, final URL schemaUrl) throws IOException {
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode schema = JsonLoader.fromURL(schemaUrl);
		final JsonNode node = mapper.valueToTree(location);
		final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
		return validator.validateUnchecked(schema, node, true);
	}

	private ProcessingReport getJsonValidationReport(final Object locationIds) throws IOException {
		final URL schemaUrl =  LocationIds.class.getResource(this.schemaUrl);
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode schema = JsonLoader.fromURL(schemaUrl);
		final JsonNode node = mapper.valueToTree(locationIds);
		final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
		return validator.validateUnchecked(schema, node, true);
	}

	@ExceptionHandler(LocationAlreadyExistsException.class)
	public ResponseEntity<MessageResponse> serviceAlreadyExistsExceptionHandler(final LocationAlreadyExistsException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(NoLocationFoundException.class)
	public ResponseEntity<MessageResponse> noServiceFoundExceptionHandler(final NoLocationFoundException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}
}
