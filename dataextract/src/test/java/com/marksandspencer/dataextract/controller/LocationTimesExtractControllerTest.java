package com.marksandspencer.dataextract.controller;

import org.mockito.InjectMocks;

public class LocationTimesExtractControllerTest extends AbstractExtractControllerTest {

    private static final String LOCATION_TIMES_DATAEXTRACT_PATH = "/api/locations/v1/times/dataextract";

    @InjectMocks
    private LocationTimesExtractController locationTimesExtractController;


    @Override
    protected AbstractExtractController getController() {
        return locationTimesExtractController;
    }

    @Override
    protected String getPath() {
        return LOCATION_TIMES_DATAEXTRACT_PATH;
    }
}
