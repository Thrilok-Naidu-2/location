package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.TestLocationStatus;
import com.marksandspencer.extractor.domain.Facilities;
import com.marksandspencer.extractor.domain.StockMaintainIndicator;
import com.marksandspencer.extractor.domain.TestLocation;
import com.marksandspencer.extractor.domain.TestOutputEvent;
import com.marksandspencer.extractor.domain.Address;
import com.marksandspencer.extractor.domain.Email;
import com.marksandspencer.extractor.domain.Telephone;

import com.marksandspencer.extractor.domain.enums.LocationEnums;
import com.marksandspencer.utils.datetime.DateParserUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class OutputEventFactory {

    private static final String SOURCE_PATH = "/api/locations/v1/id/";

    private static final String GET_LOCATION_PATH = "/api/locations/v1/id/";

    private static final String CONTENT_TYPE = "application/json";

    private static final String IDOC = "432d32393bc311eb971f00001a761958";

    private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

    public static TestOutputEvent buildOutputEvent() {

        TestLocation location = getLocation_001();
        TestOutputEvent outputEvent = new TestOutputEvent();
        outputEvent.setData(location);
        outputEvent.setDatacontenttype(CONTENT_TYPE);
        outputEvent.setId(ID);
        outputEvent.setIdoc(IDOC);
        outputEvent.setSource(SOURCE_PATH);
        outputEvent.setSpecversion("1.0");
        outputEvent.setSubject(GET_LOCATION_PATH + location.getLocationId());
        final Instant instant = Instant.parse("2021-01-20T10:57:02Z");
        outputEvent.setTime(instant);
        outputEvent.setType("enterpriseservices.location.all");
        return outputEvent;
    }

    public static TestLocation getLocation_001() {
        final TestLocation location = getLocation_001_Base();
        location.setSapSiteCode("0770");
        location.setLocationDescription("MARBLE ARCH");
        location.setLocationName("MARBLE ARCH");
        location.setTelephone(getTelephone());
        location.setEmail(getEmail());
        location.setAddress(getAddress());
        location.setLocationProfile(LocationEnums.LocationProfile.M_S_STORES);
        location.setLocationCategory(LocationEnums.LocationCategory.STORE);
        location.setCurrencyCode("GBP");
        location.setLanguage("EN");
        location.setLongitude("000.09.10.W");
        location.setLatitude("51.30.50.N");
        location.setLocationOpeningDate(LocalDate.parse("2012-12-31"));
        location.setLocationClosingDate(LocalDate.parse("9999-12-31"));
        location.setLocationStatus(getLocationStatus());
        location.setLegacyShortDesc("077");
        location.setFacilities(getFacilities());
        location.setSalesOrganisation("1000");
        location.setDistributionChannel("01");
        location.setPriceList("05");
        location.setHfssFlag("Y");
        location.setHfssDate(LocalDate.parse("9999-12-31"));
        location.setStockMaintainInd(getStockMaintainInd());
        location.setcHType(LocationEnums.CHType.CON_STORE);
        location.setFoodType(LocationEnums.FoodType.TRADING_STORE);
        location.setLocationType(LocationEnums.LocationType.AMBIENT_ONLY_DC);

        return location;
    }

    private static List<StockMaintainIndicator> getStockMaintainInd() {
        ArrayList<StockMaintainIndicator> stockMaintainIndicators = new ArrayList<>();

        StockMaintainIndicator stockMaintainIndicator = new StockMaintainIndicator();
        stockMaintainIndicator.setNodeId("F5-F01");
        stockMaintainIndicator.setIndicator(true);
        stockMaintainIndicators.add(stockMaintainIndicator);

        StockMaintainIndicator stockMaintainIndicator1 = new StockMaintainIndicator();
        stockMaintainIndicator1.setNodeId("F5-F02");
        stockMaintainIndicator1.setIndicator(true);
        stockMaintainIndicators.add(stockMaintainIndicator1);


        return stockMaintainIndicators;
    }

    private static Facilities getFacilities() {
        Facilities facilities = new Facilities();
        facilities.setBakery(true);
        facilities.setDeli(false);
        facilities.setPatisserie(false);
        facilities.setCoffeeShop(true);
        facilities.setNewSellingChannel(false);
        facilities.setCustomerOrdering(true);
        facilities.setHotFoodSeating(false);
        facilities.setFoods(true);
        facilities.setCH(true);
        return facilities;
    }

    private static TestLocationStatus getLocationStatus() {
        TestLocationStatus locationStatus = new TestLocationStatus();
        locationStatus.setBlockFromDate(LocalDate.parse("2008-09-09"));
        locationStatus.setBlockToDate(LocalDate.parse("9999-12-31"));
        locationStatus.setBlockingReason("OpenForDelivery");
        return locationStatus;
    }

    private static Address getAddress() {

        Address address = new Address();
        address.setCity("London");
        address.setPostcode("W1C 1AP");
        address.setCountry("GB");
        address.setAddressLine("458 Oxford Street");

        return address;
    }

    private static Email getEmail() {
        Email email = new Email();
        email.setEmailAddress("john.doe@gorman.com");
        email.setEmailType(LocationEnums.ContactLocationType.OFFICE_PHONE_1);
        return email;
    }

    private static Telephone getTelephone() {
        Telephone telephone = new Telephone();
        telephone.setPhoneNumber("020 7935 7954");
        telephone.setPhoneType(LocationEnums.ContactLocationType.OFFICE_PHONE_1.value());
        return telephone;
    }

    /**
     * The fields of TestLocation with mock data Changed.
     *
     */

    private static TestLocation getLocation_001_Base() {
        final TestLocation location = new TestLocation();
        location.setLocationId("5012068007704");
        return location;
    }

    private static Instant convertStringToInstant(final String timestamp) {
        return DateParserUtils.formatDateTime(timestamp);
    }
}
