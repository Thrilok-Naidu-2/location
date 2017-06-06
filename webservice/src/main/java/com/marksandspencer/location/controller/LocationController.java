package com.marksandspencer.location.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jackson.JsonLoader;
import com.github.fge.jsonschema.core.report.ProcessingReport;
import com.github.fge.jsonschema.main.JsonSchemaFactory;
import com.github.fge.jsonschema.main.JsonValidator;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.wrappers.request.LocationIds;
import com.marksandspencer.location.domain.wrappers.request.SapSiteCodes;
import com.marksandspencer.location.domain.wrappers.response.LocationListWrapper;
import com.marksandspencer.location.domain.wrappers.response.LocationListingListWrapper;
import com.marksandspencer.location.domain.LocationListing;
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

	private final String locationsSchemaUrl = "/contract/raml/requests/details-locations-locationIds.schema.json";

	private final String sapSchemaUrl = "/contract/raml/requests/details-locations-sapSiteCodes.schema.json";

    public LocationController(final LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * Get {@link LocationListingListWrapper} with optional sorting.
     * @param pageable what to sort by and order in which to sort .i.e asc or dsc.
     * @return {@link LocationListingListWrapper}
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
	public ResponseEntity<LocationListingListWrapper> getAllLocations(final Pageable pageable) {
        return new ResponseEntity<>(new LocationListingListWrapper((PageImpl<LocationListing>) locationService.getLocationListing(pageable)), HttpStatus.OK);
	}

	/**
	 * Search Location.
	 * @return {@link LocationListingListWrapper}
	 */
	@RequestMapping(value = "/v1/search", method = RequestMethod.GET, produces = "application/json")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "page", dataType = "integer", paramType = "query",
					value = "Results page you want to retrieve (0..N)"),
			@ApiImplicitParam(name = "size", dataType = "integer", paramType = "query",
					value = "Number of records per page."),
			@ApiImplicitParam(name = "sort", allowMultiple = true, dataType = "string", paramType = "query",
					value = "Sorting criteria in the format: property(,asc|desc). "
							+ "Default sort order is ascending. "
							+ "Multiple sort criteria are supported.")
					})
	public ResponseEntity<LocationListingListWrapper> searchLocations(final Pageable pageable , @RequestParam(value = "locationId", required = false) final String idRegex, @RequestParam(value = "locationName", required = false) final String nameRegex) {
		return new ResponseEntity(new LocationListingListWrapper((PageImpl<LocationListing>) locationService.searchLocations(idRegex, nameRegex, pageable)), HttpStatus.OK);
	}

    /**
     * Get {@link Location} based on LocationId.
     * @param locationId LocationId of location.
     * @return {@link Location}
     */
	@RequestMapping(value = "/v1/id/{locationId}", method = RequestMethod.GET)
	public ResponseEntity<Location> getLocationByLocationId(@PathVariable final String locationId) {
		return new ResponseEntity<>(locationService.getLocationById(locationId), HttpStatus.OK);
	}

	/**
	 * Returns a list of the given locations.
	 *
	 * @param locationIds the location ids.
	 * @return {@link MessageResponse} containing locations detail for the given location.
	 */
	@RequestMapping(value = "/v1/details", method = RequestMethod.POST , consumes = {"application/json"})
	public ResponseEntity getLocations(@Valid @RequestBody final LocationIds locationIds) {
		final MessageResponse msg = new MessageResponse();

		try {

			final ProcessingReport report = getJsonLocationsValidationReport(locationIds);
			if (report.isSuccess()) {
				return new ResponseEntity<>(new LocationListWrapper(locationService.getLocationById(locationIds.getLocationId())), HttpStatus.OK);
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
	 * Returns a location matching SapSiteCode.
	 *
	 * @param sapSiteCode 4 digit code.
	 * @return {@link MessageResponse} containing locations detail for the given location.
	 */

	@RequestMapping(value = "/v1/details", method = RequestMethod.GET)
	public ResponseEntity getSapCodeLocation(@RequestParam(value = "sapSiteCode", required = true) final String sapSiteCode) {
	    if (sapSiteCode.length() == 4) {
            return new ResponseEntity<>(locationService.getLocationBySapSiteCode(sapSiteCode), HttpStatus.OK);
        } else {
            final MessageResponse msg = new MessageResponse();
            msg.setMessage("sapSiteCode must be only 4 digits");
            return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
        }
	}

	/**
	 * Returns a list of the given SapSiteCodes.
	 *
	 * @param sapSiteCodes the sapSiteCode ids.
	 * @return {@link MessageResponse} containing locations detail for the given location.
	 */
	@RequestMapping(value = "/v1/details/sapSiteCode", method = RequestMethod.POST , consumes = {"application/json"})
	public ResponseEntity getSapCodeLocations(@Valid @RequestBody final SapSiteCodes sapSiteCodes) {
		final MessageResponse msg = new MessageResponse();

		try {

			final ProcessingReport report = getJsonSapValidationReport(sapSiteCodes);
			if (report.isSuccess()) {
				return new ResponseEntity<>(new LocationListWrapper(locationService.getLocationsBySapSiteCode(sapSiteCodes.getSapSiteCode())), HttpStatus.OK);
			} else {
				msg.setMessage(report.toString());
				return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
			}

		} catch (IOException e) {
			msg.setMessage("Unable to load json schema");
			return new ResponseEntity<>(msg, HttpStatus.BAD_REQUEST);
		}
	}

	private ProcessingReport getJsonLocationsValidationReport(final Object location, final URL schemaUrl) throws IOException {
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode schema = JsonLoader.fromURL(schemaUrl);
		final JsonNode node = mapper.valueToTree(location);
		final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
		return validator.validateUnchecked(schema, node, true);
	}

	private ProcessingReport getJsonLocationsValidationReport(final Object locationIds) throws IOException {
		final URL schemaUrl =  LocationIds.class.getResource(this.locationsSchemaUrl);
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode schema = JsonLoader.fromURL(schemaUrl);
		final JsonNode node = mapper.valueToTree(locationIds);
		final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
		return validator.validateUnchecked(schema, node, true);
	}

	private ProcessingReport getJsonSapValidationReport(final Object sapSiteCodes) throws IOException {
		final URL schemaUrl =  SapSiteCodes.class.getResource(this.sapSchemaUrl);
		final ObjectMapper mapper = new ObjectMapper();
		final JsonNode schema = JsonLoader.fromURL(schemaUrl);
		final JsonNode node = mapper.valueToTree(sapSiteCodes);
		final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
		return validator.validateUnchecked(schema, node, true);
	}

	@ExceptionHandler(LocationAlreadyExistsException.class)
	public ResponseEntity<MessageResponse> locationAlreadyExistsExceptionHandler(final LocationAlreadyExistsException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(NoLocationFoundException.class)
	public ResponseEntity<MessageResponse> noLocationFoundExceptionHandler(final NoLocationFoundException ex) {
		return new ResponseEntity<>(new MessageResponse(ex.getMessage()), HttpStatus.NOT_FOUND);
	}
}
