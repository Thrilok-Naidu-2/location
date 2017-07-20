package com.marksandspencer.dataextract.controller;

import com.marksandspencer.blob.service.BlobManager;
import com.marksandspencer.dataextract.configuration.Constant;
import com.marksandspencer.dataextract.service.DataExtractService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DataExtractController {


    private final DataExtractService dataExtractService;

    private final BlobManager blobManager;

    public DataExtractController(final DataExtractService dataExtractService, final BlobManager blobManager) {
        this.dataExtractService = dataExtractService;
        this.blobManager = blobManager;
    }

    @RequestMapping(value = "/api/locations/v1/dataextract", method = RequestMethod.GET)
    public ResponseEntity<String> extractData() {
        String message = Constant.DATA_EXTRACTION_HAS_STARTED_MESSAGE;
        if (!dataExtractService.isDataExtractionRunning()) {
            if (dataExtractService.getLatestExtract()) {
                dataExtractService.extractData();
            } else {
                final String sasUri = blobManager.getSharedAccessSignatureUriWithPolicy();
                message = sasUri;
            }
        } else {
            message = Constant.DATA_EXTRACTION_NOT_COMPLETED_MESSAGE;
        }
        return new ResponseEntity<>(message, HttpStatus.CREATED);
    }

}
