package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.Address;
import com.marksandspencer.dataextract.domain.Facilities;
import com.marksandspencer.dataextract.domain.Location;
import com.marksandspencer.dataextract.domain.LocationEnums;
import com.marksandspencer.dataextract.domain.LocationStatus;
import com.marksandspencer.dataextract.domain.Telephone;

import java.time.LocalDate;


public class LocationFactory {

    private static final String LOCATION_ID = "0000000012340";

    private static final String LOCATION_NAME = "TEST RETAIL PARK";

    private static final String LOCATION_DESCRIPTION = "TEST RETAIL PARK DESCRIPTION";

    private static final String SAP_SITE_CODE = "1379";

    LocationFactory() {
    }

    public static Location createDefaultTestLocation() {

        Location location = new Location();
        location.setLocationId(LOCATION_ID);
        location.setLocationName(LOCATION_NAME);
        location.setSapSiteCode(SAP_SITE_CODE);
        location.setLocationDescription(LOCATION_DESCRIPTION);
        location.setLocationProfile(LocationEnums.LocationProfile.DUMMY_STORES_M_S);
        location.setLocationCategory(LocationEnums.LocationCategory.STORE);
        location.setCurrencyCode("GBP");
        location.setLanguage("EN");
        location.setLocationOpeningDate(LocalDate.of(1999, 11, 7));
        location.setLocationClosingDate(LocalDate.of(2018, 1, 2));
        location.setOperatorId("N0100007");
        Facilities facilities = new Facilities();
        facilities.setFoods(true);
        facilities.setcH(true);
        location.setFacilities(facilities);
        Address address = new Address();
        address.setAddressLine("test address line");
        address.setCity("Test City");
        address.setCountry("GB");
        address.setPostcode("T110TT");
        location.setAddress(address);

        LocationStatus locationStatus = new LocationStatus();
        locationStatus.setBlockingReason("CreationInProgress");
        locationStatus.setBlockFromDate(LocalDate.now());
        locationStatus.setBlockToDate(LocalDate.now());
        location.setLocationStatus(locationStatus);

        Telephone telephone = new Telephone();
        telephone.setPhoneNumber("123456789");
        telephone.setPhoneType("Office1");
        location.setTelephone(telephone);

        location.setDistributionChannel("01");
        location.setSalesOrganisation("1000");
        location.setPriceList("05");
        location.setHfssFlag("Y");
        location.setHfssDate(LocalDate.now());
        return location;
    }


}
