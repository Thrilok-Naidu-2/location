package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.LocationGroup;
import com.marksandspencer.location.service.LocationGroupService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/locations", produces = {"application/json"})
public class LocationGroupController {

    @Autowired
    private LocationGroupService locationGroupService;

    /**
     * Get {@link LocationGroup} based on LocationId.
     *
     * @param locationId LocationId of location.
     * @return {@link LocationGroup}
     */
    @Operation(description = "This will return locationgroups by locationId.")
    @RequestMapping(value = "/v1/locationgroup/{locationId}", method = RequestMethod.GET, produces = "application/json")
    public ResponseEntity<LocationGroup> getLocationGroupById(@PathVariable final String locationId) {
        return new ResponseEntity<>(locationGroupService.getLocationGroupById(locationId), HttpStatus.OK);
    }

}
