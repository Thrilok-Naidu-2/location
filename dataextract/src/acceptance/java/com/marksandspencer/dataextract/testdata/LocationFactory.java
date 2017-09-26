package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.Address;
import com.marksandspencer.dataextract.domain.Location;
import com.marksandspencer.dataextract.domain.LocationStatus;

import java.time.LocalDate;


public class LocationFactory {



    private static final String LOCATION_ID = "12340";

    private static final String LOCATION_NAME = "TEST RETAIL PARK";

    private static final String LOCATION_DESCRIPTION = "TEST RETAIL PARK DESCRIPTION";

    private static final String SAP_SITE_CODE = "1379";


    public static Location createDefaultTestLocation() {

        Location location = new Location();
        location.setLocationId(LOCATION_ID);
        location.setLocationName(LOCATION_NAME);
        location.setSapSiteCode(SAP_SITE_CODE);
        location.setLocationDescription(LOCATION_DESCRIPTION);
        Address address = new Address();
        address.setAddressLine("test address line");
        address.setCity("Test City");
        address.setCountry("Test Country");
        address.setPostcode("T110TT");
        location.setAddress(address);
        LocationStatus locationStatus = new LocationStatus();
        locationStatus.setBlockingReason("Test Reason");
        locationStatus.setBlockFromDate(LocalDate.now());
        locationStatus.setBlockToDate(LocalDate.now());
        location.setLocationStatus(new LocationStatus());
        location.setTelephone("123456789");
        location.setLocationProfile(Location.LocationProfile.DUMMY_STORES_M_S);
        location.setLocationCategory(Location.LocationCategory.STORE);
        location.setLocationClass("kkkk");
        location.setCurrencyCode("GBP");
        location.setLocationOpeningDate(null);
        location.setLocationClosingDate(null);


        return location;
    }


}
