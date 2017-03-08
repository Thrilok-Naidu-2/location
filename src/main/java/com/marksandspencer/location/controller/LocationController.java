package com.marksandspencer.location.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.github.fge.jsonschema.main.JsonValidator;
import com.marksandspencer.location.configuration.MockConfig;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationList;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.domain.response.MessageResponse;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;

@RestController
@RequestMapping(value = "/api/locations", produces = {"application/json", "application/xml"})
public class LocationController {

    private final MockConfig mockConfig;

	private final LocationService locationService;

    public LocationController(final LocationService locationService, final MockConfig mockConfig) {
        this.mockConfig = mockConfig;
        this.locationService = locationService;
    }

	@RequestMapping(value = "/v1/listing", method = RequestMethod.GET)
	public ResponseEntity<LocationList> getAllLocations() {
		if (mockConfig.getData()) {
            final ArrayList<LocationListing> locationList = LocationFactory.getLocationList();
            return new ResponseEntity<LocationList>(new LocationList(locationList), HttpStatus.OK);
        }
		return new ResponseEntity<LocationList>(new LocationList(locationService.getLocationsListings()), HttpStatus.OK);
	}

	@RequestMapping(value = "/v1/{locationId}", method = RequestMethod.GET)
	public ResponseEntity<Location> getLocationByLocationId(@PathVariable final String locationId) {
        if (mockConfig.getData()) {
            return new ResponseEntity<Location>(LocationFactory.getLocation(), HttpStatus.OK);
        }
		return new ResponseEntity<Location>(locationService.getLocationById(locationId), HttpStatus.OK);
	}

	/**
	 * This controller method is to post a new service into the database.  It checks the json against our contracted json.
	 *
	 * @param location attempted json of a new service
	 * @return A success or failure message.
	 */
	@RequestMapping(value = "/v1/{locationId}", method = RequestMethod.PUT, consumes = {"application/json", "application/xml"})
	public ResponseEntity<MessageResponse> addLocation(@PathVariable final String locationId, @Valid @RequestBody final Location location) {
		final MessageResponse msg = new MessageResponse();
        if (mockConfig.getData()) {
        	msg.setMessage("insert successful, id is : 0007");
            return new ResponseEntity<MessageResponse>(msg, HttpStatus.CREATED);
        }
		try {
			final ProcessingReport report = getJsonValidationReport(location, LocationService.class.getResource("/contract/raml/put-locations-locationId.schema.json"));
			if (report.isSuccess()) {
				if (!locationService.existsByLocationId(locationId)) {
					locationService.addLocation(location);
					msg.setMessage("Successful Addition");
					return new ResponseEntity<MessageResponse>(msg, HttpStatus.CREATED);
				} else {
					msg.setMessage("The given location already exists");
					return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
				}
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
		if (mockConfig.getData()) {
			msg.setMessage("You are mocking the data!");
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.NO_CONTENT);
		}
		try {
			final ProcessingReport report = getJsonValidationReport(location, LocationService.class.getResource("/contract/raml/post-locations-locationId.schema.json"));
			if (report.isSuccess()) {
				if (locationService.existsByLocationId(locationId)) {
					location.setLocationId(locationService.getLocationById(locationId).getLocationId());
					locationService.updateLocation(location);
					msg.setMessage("Location updated");
					return new ResponseEntity<MessageResponse>(msg, HttpStatus.NO_CONTENT);
				} else {
					msg.setMessage("Unable to find the given Location Id:" + locationId);
					return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
				}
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
		if (mockConfig.getData()) {
			msg.setMessage("You are mocking the data!");
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.NO_CONTENT);
		}
		if (locationService.existsByLocationId(locationId)) {
			locationService.deleteByLocationId(locationId);
			msg.setMessage("Service has been deleted");
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.NO_CONTENT);
		} else {
			msg.setMessage("Unable to find the given Location Id for deletion:" + locationId);
			return new ResponseEntity<MessageResponse>(msg, HttpStatus.BAD_REQUEST);
		}
	}

	private ProcessingReport getJsonValidationReport(final Object location, final URL schemaUrl) throws IOException {
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode schema = JsonLoader.fromURL(schemaUrl);
		final JsonNode node = mapper.valueToTree(location);
		final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
		return validator.validateUnchecked(schema, node, true);
	}
}
