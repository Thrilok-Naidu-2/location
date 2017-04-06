package com.marksandspencer.location.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.github.fge.jsonschema.main.JsonValidator;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationList;
import com.marksandspencer.location.domain.response.MessageResponse;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.service.EventHubService;
import com.marksandspencer.location.service.LocationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;


import javax.validation.Valid;
import java.io.IOException;
import java.net.URL;

@RestController
@RequestMapping(value = "/api/locations", produces = {"application/json", "application/xml"})
public class LocationController {

	private final LocationService locationService;

	private final EventHubService eventHubService;

    public LocationController(final LocationService locationService, final EventHubService eventHubService) {
        this.locationService = locationService;
        this.eventHubService = eventHubService;
    }

    /**
     * Get location listing.
     * @return {@link LocationList}
     */
	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
	public ResponseEntity<LocationList> getAllLocations() {
		return new ResponseEntity<>(new LocationList(locationService.getLocationsListings()), HttpStatus.OK);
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
     * Get location listing sorted on LocationId ascending (a -> z).
     * @return {@link LocationList}
     */
//	@RequestMapping(value = "/v1/listingSortedByLocationId", method = RequestMethod.GET)
//	public ResponseEntity<LocationList> getAllLocationsSortedByLocationaId() {
//		return new ResponseEntity<>(new LocationList(locationService.getLocationsListingsSortedOnLocationId()), HttpStatus.OK);
//	}
//
//    /**
//     * Get location listing sorted on Type ascending (a -> z).
//     * @return {@link LocationList}
//     */
//    @RequestMapping(value = "/v1/listingSortedByType", method = RequestMethod.GET)
//    public ResponseEntity<LocationList> getAllLocationsSortedByType() {
//        return new ResponseEntity<>(new LocationList(locationService.getLocationsListingsSortedOnType()), HttpStatus.OK);
//    }
//
//    /**
//     * Get location listing sorted on Name ascending (a -> z).
//     * @return {@link LocationList}
//     */
//    @RequestMapping(value = "/v1/listingSortedByName", method = RequestMethod.GET)
//    public ResponseEntity<LocationList> getAllLocationsSortedByName() {
//        return new ResponseEntity<>(new LocationList(locationService.getLocationsListingsSortedOnName()), HttpStatus.OK);
//    }
//
//    /**
//     * Get {@link Location} based on name and postcode.
//     * @param name is the name of the Location.
//     * @param postcode is the postcode of the location.
//     * @return {@link Location}
//     */
//    @RequestMapping(value = "/v1/nameAndPostcode/{name}/{postcode}", method = RequestMethod.GET)
//    public ResponseEntity<Location> getLocationByNameAndPostcode(@PathVariable final String name, @PathVariable final String postcode) {
//        return new ResponseEntity<>(locationService.findByNameAndPostcode(name, postcode), HttpStatus.OK);
//    }
//
//    /**
//     * Get {@link Location} based on name or postcode.
//     * @param name is the name of the Location.
//     * @param postcode is the postcode of the location.
//     * @return {@link Location}
//     */
//    @RequestMapping(value = "/v1/nameOrPostcode/{name}/{postcode}", method = RequestMethod.GET)
//    public ResponseEntity<Location> getLocationByNameOrPostcode(@PathVariable final String name, @PathVariable final String postcode) {
//        return new ResponseEntity<>(locationService.findByNameOrPostcode(name, postcode), HttpStatus.OK);
//    }

	/**
	 * This controller method is to post a new service into the database.  It checks the json against our contracted json.
	 *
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

	@RequestMapping(value = "/v1/{locationId}", method = RequestMethod.POST , consumes = {"application/json", "application/xml"})
	public ResponseEntity<MessageResponse> update(@PathVariable final String locationId, @Valid @RequestBody final Location location) {
		final MessageResponse msg = new MessageResponse();
		try {
			final ProcessingReport report = getJsonValidationReport(location, LocationService.class.getResource("/contract/raml/post-locations-locationId.schema.json"));
			if (report.isSuccess()) {
				locationService.updateLocation(location);
				msg.setMessage("Successfully updated Location");
				return new ResponseEntity<MessageResponse>(msg, HttpStatus.OK);
			} else {
				msg.setMessage(report.toString());
				return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
			}
		} catch (IOException e) {
			msg.setMessage("Unable to load json schema");
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
		}
	}

	@RequestMapping(value = "/v1/{locationId}", method = RequestMethod.DELETE )
	public ResponseEntity<MessageResponse> delete(@PathVariable final String locationId) {
		final MessageResponse msg = new MessageResponse();
		if (locationService.existsByLocationId(locationId)) {
			locationService.deleteByLocationId(locationId);
			msg.setMessage("Service has been successfully deleted");
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.OK);
		} else {
			msg.setMessage("Unable to find the given Location Id for deletion:" + locationId);
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
		}
	}

	@RequestMapping(value = "/v1/send/{message}", method = RequestMethod.PUT )
	public ResponseEntity<MessageResponse> sendToEventHub(@PathVariable final String message) {
		final MessageResponse msg = new MessageResponse();
		try {
			eventHubService.sendEvent(message);
		} catch (Exception e) {
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
		}

		return new ResponseEntity<MessageResponse>(msg, HttpStatus.OK);
	}

	private ProcessingReport getJsonValidationReport(final Object location, final URL schemaUrl) throws IOException {
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode schema = JsonLoader.fromURL(schemaUrl);
		final JsonNode node = mapper.valueToTree(location);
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
