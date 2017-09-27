package com.marksandspencer.dataextract.controller;

import org.mockito.InjectMocks;

public class LocationExtractControllerTest extends AbstractExtractControllerTest {

    private static final String LOCATION_DATAEXTRACT_PATH = "/api/locations/v1/dataextract";

    @InjectMocks
    private LocationExtractController locationExtractController;


    @Override
    protected AbstractExtractController getController() {
        return locationExtractController;
    }

    @Override
    protected String getPath() {
        return LOCATION_DATAEXTRACT_PATH;
    }
}
