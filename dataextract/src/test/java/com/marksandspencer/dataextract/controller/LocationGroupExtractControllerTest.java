package com.marksandspencer.dataextract.controller;

import org.mockito.InjectMocks;

public class LocationGroupExtractControllerTest extends AbstractExtractControllerTest {

    private static final String LOCATION_GROUP_DATAEXTRACT_PATH = "/api/locations/v1/dataextract/groups";

    @InjectMocks
    private LocationGroupExtractController locationGroupExtractController;


    @Override
    protected AbstractExtractController getController() {
        return locationGroupExtractController;
    }

    @Override
    protected String getPath() {
        return LOCATION_GROUP_DATAEXTRACT_PATH;
    }
}
