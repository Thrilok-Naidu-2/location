package com.marksandspencer.location.controller;


import com.marksandspencer.location.domain.location.times.ui.LocationTimesUI;
import com.marksandspencer.location.domain.response.MessageResponse;
import com.marksandspencer.location.service.LocationTimesUiService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/locations", produces = {"application/json"})
public class LocationTimesUiController {

    private final LocationTimesUiService locationTimesUiService;

    public LocationTimesUiController(final LocationTimesUiService locationTimesUiService) {
        this.locationTimesUiService = locationTimesUiService;
    }

    /**
     * Returns  locationTimes for the given location id.
     *
     * @param sapSiteCode the location id.
     * @return {@link MessageResponse} containing locationTimes detail for the given location.
     */


    @Operation(summary = "This will return location times by sapSiteCode.")
    @RequestMapping(value = "/v1/times/sapSiteCode/{sapSiteCode}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<LocationTimesUI> getLocationTimesBysapSiteCode(@PathVariable final String sapSiteCode) {
        return new ResponseEntity<>(locationTimesUiService.getLocationTimesBysapSiteCode(sapSiteCode), HttpStatus.OK);
    }

    @Operation(summary = "This will return location times by locationId.")
    @RequestMapping(value = "/v1/times/updateLocation/", method = RequestMethod.POST)
    public ResponseEntity<MessageResponse> updateLocationData(@RequestBody final LocationTimesUI locationTimesUI) {
        return new ResponseEntity<MessageResponse>(locationTimesUiService.updateLocationData(locationTimesUI), HttpStatus.OK);
    }


}
