package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.domain.response.DataExtractResponse;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/locations/v1", produces = MediaType.APPLICATION_JSON_VALUE)
public class LocationTimesExtractController extends AbstractExtractController {

    @Autowired
    public LocationTimesExtractController(
            @Qualifier("locationTimesDataExtractService") DataExtractService dataExtractService,
            @Qualifier("locationTimesResponseBuilder") ResponseBuilder responseBuilder) {
        super(dataExtractService, responseBuilder);
    }

    @Override
    @RequestMapping(value = "/dataextract/times", method = RequestMethod.GET)
    public ResponseEntity<DataExtractResponse> getDataExtract()  {
        return super.getDataExtract();
    }

}
