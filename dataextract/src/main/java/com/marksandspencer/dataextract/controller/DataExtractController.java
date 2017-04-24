package com.marksandspencer.dataextract.controller;

import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

/**
 * Created by b8569616_Sachin_Shetty on 20/04/2017.
 */

@RestController
public class DataExtractController {


    private final DataExtractService dataExtractService;

    public DataExtractController(final DataExtractService dataExtractService) {
        this.dataExtractService = dataExtractService;
    }

    @RequestMapping(value="/api/v1/extractdata", method= RequestMethod.GET)
    public ResponseEntity<String> extractData() throws IOException {

        String message = "Data Extraction has started";
        if (!dataExtractService.isDataExtractionRunning()) {
            dataExtractService.extractData();
        }
        else {
            message = "Data Extraction is still going on";
        }

        return new ResponseEntity<String>(message, HttpStatus.CREATED);
    }

}
