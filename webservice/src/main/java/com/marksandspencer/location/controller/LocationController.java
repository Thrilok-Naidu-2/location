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
import com.marksandspencer.location.service.LocationService;
import com.marksandspencer.location.exception.ValidationException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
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
import org.springframework.beans.factory.annotation.Value;

import java.io.IOException;
import java.net.URL;

import static io.swagger.v3.oas.annotations.enums.ParameterIn.QUERY;

@RestController
@RequestMapping(value = "/api/locations", produces = {"application/json"})
public class LocationController {

    private final LocationService locationService;

    private final String locationsSchemaUrl = "/contract/raml/requests/details-locations-locationIds.schema.json";

    private final String sapSchemaUrl = "/contract/raml/requests/details-locations-sapSiteCodes.schema.json";

    @Value("${paging.size.max}")
    private Integer maximumPageSizeForLocation = 1999;

    public LocationController(final LocationService locationService) {
        this.locationService = locationService;
    }

    /**
     * Get {@link LocationListingListWrapper} with optional sorting.
     *
     * @param pageable what to sort by and order in which to sort .i.e asc or dsc.
     * @return {@link LocationListingListWrapper}
     */
    @Operation(summary = "This will return entire Location details available in ES location collection")
    @Parameters({
            @Parameter(name = "page", schema = @Schema(implementation = Integer.class), in = QUERY,
                    description = "Results page you want to retrieve (0..N)"),
            @Parameter(name = "size", schema = @Schema(implementation = Integer.class), in = QUERY,
                    description = "Number of records per page."),
            @Parameter(name = "sort", schema = @Schema(implementation = String.class), in = QUERY,
                    description = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    @RequestMapping(value = "/v1/listing", method = RequestMethod.GET, produces = {"application/json"})
    public ResponseEntity<LocationListingListWrapper> getAllLocations(final Pageable pageable) {
        if (pageable.getPageSize() > maximumPageSizeForLocation) {
            throw new ValidationException("Page size has exceeded the maximum limit of " + maximumPageSizeForLocation);
        }
        return new ResponseEntity<>(new LocationListingListWrapper((PageImpl<LocationListing>) locationService.getLocationListing(pageable)), HttpStatus.OK);
    }

    /**
     * Search Location.
     *
     * @return {@link LocationListingListWrapper}
     */
    @Operation(summary = "This will return Location Details based on the Location Id(GLN) provided")
    @RequestMapping(value = "/v1/search", method = RequestMethod.GET, produces = "application/json")
    @Parameters({
            @Parameter(name = "page", schema = @Schema(implementation = Integer.class), in = QUERY,
                    description = "Results page you want to retrieve (0..N)"),
            @Parameter(name = "size", schema = @Schema(implementation = Integer.class), in = QUERY,
                    description = "Number of records per page."),
            @Parameter(name = "sort", schema = @Schema(implementation = String.class), in = QUERY,
                    description = "Sorting criteria in the format: property(,asc|desc). "
                            + "Default sort order is ascending. "
                            + "Multiple sort criteria are supported.")})
    public ResponseEntity<LocationListingListWrapper> searchLocations(
            final Pageable pageable,
            @RequestParam(value = "locationId", required = false) final String idRegex,
            @RequestParam(value = "locationName", required = false) final String nameRegex,
            @RequestParam(value = "salesOrganisation", required = false) final String salesOrgRegex) {
        if (pageable.getPageSize() > maximumPageSizeForLocation) {
            throw new ValidationException("Page size has exceeded the maximum limit of " + maximumPageSizeForLocation);
        }
        return new ResponseEntity(new LocationListingListWrapper((PageImpl<LocationListing>) locationService.searchLocations(idRegex, nameRegex, salesOrgRegex, pageable)), HttpStatus.OK);
    }

    /**
     * Get {@link Location} based on LocationId.
     *
     * @param locationId LocationId of location.
     * @return {@link Location}
     */
    @Operation(summary = "This will return Location details by locationId")
    @RequestMapping(value = "/v1/id/{locationId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<Location> getLocationByLocationId(@PathVariable final String locationId) {
        return new ResponseEntity<>(locationService.getLocationById(locationId), HttpStatus.OK);
    }

    /**
     * Returns a list of the given locations.
     *
     * @param locationIds the location ids.
     * @return {@link MessageResponse} containing locations detail for the given location.
     */
    @Operation(summary = "This will return Location details by locationId")
    @RequestMapping(value = {"/v1/details", "v1/ids"}, method = RequestMethod.POST, consumes = {"application/json"}, produces = {"application/json"})
    public ResponseEntity getLocations(@Valid @RequestBody final LocationIds locationIds) {
        final MessageResponse msg = new MessageResponse();

        try {

            final ProcessingReport report = getJsonValidationReport(locationIds, LocationIds.class.getResource(this.locationsSchemaUrl));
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

    @Operation(summary = "This will return Location details by sapSiteCode")
    @RequestMapping(value = "/v1/details", method = RequestMethod.GET, produces = {"application/json"})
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
    @Operation(summary = "This will return Location details by sapSiteCode or sapSiteCodes")
    @RequestMapping(value = {"/v1/details/sapSiteCode", "/v1/details/sapSiteCodes"}, method = RequestMethod.POST, consumes = {"application/json"}, produces = {"application/json"})
    public ResponseEntity getSapCodeLocations(@Valid @RequestBody final SapSiteCodes sapSiteCodes) {
        final MessageResponse msg = new MessageResponse();

        try {

            final ProcessingReport report = getJsonValidationReport(sapSiteCodes, SapSiteCodes.class.getResource(this.sapSchemaUrl));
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

    private ProcessingReport getJsonValidationReport(final Object location, final URL schemaUrl) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        final JsonNode schema = JsonLoader.fromURL(schemaUrl);
        final JsonNode node = mapper.valueToTree(location);
        final JsonValidator validator = JsonSchemaFactory.byDefault().getValidator();
        return validator.validateUnchecked(schema, node, true);
    }

}
