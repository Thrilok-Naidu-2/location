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
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.domain.LocationsList;
import com.marksandspencer.location.domain.response.MessageResponse;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.service.LocationService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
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
     * @param siteRegex search keyword.
     * @param pageable what to sort by and order in which to sort .i.e asc or dsc.
     * @return {@link LocationList}
     */
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")})
	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
	public ResponseEntity<LocationList> getAllLocations(@RequestParam(value = "siteRegex", required = false) final String siteRegex,
														final Pageable pageable) {
        return new ResponseEntity<>(new LocationList((PageImpl<LocationListing>) locationService.getLocationListing(siteRegex, pageable)), HttpStatus.OK);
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
