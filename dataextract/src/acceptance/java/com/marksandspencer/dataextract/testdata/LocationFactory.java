package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.Location;


public class LocationFactory {



    private static final String LOCATION_ID = "12340";

    private static final String LOCATION_NAME = "TEST RETAIL PARK";

    private static final String SAP_SITE_CODE = "1379";


    public static Location createDefaultTestLocation() {

        Location location = new Location();
        location.setLocationId(LOCATION_ID);
        location.setLocationName(LOCATION_NAME);
        location.setSapSiteCode(SAP_SITE_CODE);

        return location;
    }


}
