package com.marksandspencer.location.factory;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.Facilities;
import com.marksandspencer.location.domain.Address;
import com.marksandspencer.location.domain.LocationStatus;

import com.marksandspencer.location.domain.LocationEnums;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.domain.Telephone;
import com.marksandspencer.location.domain.location.times.ui.FacilitiesUI;
import com.marksandspencer.location.domain.location.times.ui.LocationTimesUI;
import com.marksandspencer.location.domain.location.times.ui.Service;
import com.marksandspencer.location.domain.location.times.ui.HourTypes;
import com.marksandspencer.location.domain.location.times.ui.SpecialHours;
import com.marksandspencer.location.domain.location.times.ui.CoreHours;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LocationFactory {

    public static final String DEFAULT_LOCATION_ID = "0000000178945";

    private static final String LONDON = "London";

    private static final String DEPOT = "Depot";

    private static final String DONNINGTON = "Donnington";

    private static final String MANCHESTER = "Manchester";

    private LocationFactory() {
    }

    /**
     * Create a mock list of locations.
     *
     * @return List {@link LocationListing}
     */
    public static List<LocationListing> getLocationList() {

        final ArrayList<LocationListing> listing = new ArrayList<>();

        final LocationListing list_one = new LocationListing();
        list_one.setLocationId("0000000001234");
        list_one.setLocationName("Marble Arch");
        list_one.setLocationDescription("Store");
        list_one.setLegacyShortDesc("137");
        list_one.setSapSiteCode("1371");
        list_one.setSalesOrganisation("6060");
        list_one.setLocationType(LocationEnums.LocationType.IN_STORE_CAFE);
        listing.add(list_one);

        final LocationListing list_two = new LocationListing();
        list_two.setLocationId("0000000007845");
        list_two.setLocationName("Bradford NDC");
        list_two.setLocationDescription(DEPOT);
        list_two.setLegacyShortDesc("917");
        list_two.setSapSiteCode("1379");
        list_one.setSalesOrganisation("6049");
        list_two.setLocationType(LocationEnums.LocationType.NDC);
        listing.add(list_two);

        return listing;
    }

    /**
     * Create a mock page of locations.
     *
     * @return Page {@link LocationListing}
     */
    public static Page<LocationListing> getLocationListPage() {
        Pageable pageable = PageRequest.of(0, 10);
        return new PageImpl<>(getLocationList(), pageable, 1);
    }

    /**
     * The fields of Location with mock data added.
     *
     * @return {@link Location}
     */
    public static Location getLocation() {
        final Location location = new Location();
        location.setLocationId(DEFAULT_LOCATION_ID);
        location.setSapSiteCode("0123");
        location.setLocationName(DONNINGTON);
        location.setLocationCategory(LocationEnums.LocationCategory.DISTRIBUTION_CENTER);

        final Telephone telephone = new Telephone();
        telephone.setPhoneNumber("01304234234");
        telephone.setPhoneType("Office1");
        location.setTelephone(telephone);

        location.setSalesOrganisation("1000");
        location.setDistributionChannel("0");
        location.setCurrencyCode("GBP");
        location.setLanguage("EN");
        location.setLocationDescription(MANCHESTER);
        location.setLocationProfile(LocationEnums.LocationProfile.DO_NOT_USE);

        final Facilities facilities = new Facilities();
        facilities.setFoods(true);
        facilities.setcH(true);
        location.setFacilities(facilities);

        final Address address = new Address();
        address.setAddressLine("12 Road Street");
        address.setPostcode("M2 3FG");
        address.setCountry("UK");
        address.setCity(MANCHESTER);
        location.setAddress(address);

        final LocationStatus locationStatus = new LocationStatus();
        locationStatus.setBlockingReason("TemporaryClosure");
        location.setLocationStatus(locationStatus);
        location.setHfssFlag("Y");
        location.setHfssDate(LocalDate.of(2022, 1, 2));
        return location;
    }

    /**
     * The fields of Location for Listing with mock data added.
     *
     * @return {@link Location}
     */
    public static Location getLocationForListing() {
        final Location service = new Location();
        service.setLocationId(DEFAULT_LOCATION_ID);
        service.setLocationName(DONNINGTON);
        service.setLocationCategory(LocationEnums.LocationCategory.DISTRIBUTION_CENTER);
        service.setLocationStatus(new LocationStatus());
        service.setLocationDescription(LONDON);
        return service;
    }

    /**
     * Get a list of Locations.
     *
     * @return Page<>{@link Location}
     */
    public static List<Location> getLocationsList() {
        final ArrayList<Location> locations = new ArrayList<>();

        final Address address = new Address();
        address.setAddressLine("12 Road Street");
        address.setPostcode("M2 3FG");
        address.setCountry("UK");
        address.setCity(MANCHESTER);
        final Telephone telephone = new Telephone();
        telephone.setPhoneNumber("01304234234");
        telephone.setPhoneType("Office1");
        final LocationStatus locationStatus = new LocationStatus();
        locationStatus.setBlockingReason("SiteClosing");

        final Location location = new Location();
        location.setLocationName("Oxford Street");
        location.setLocationId("0000000378945");
        location.setLocationDescription(LONDON);
        location.setCurrencyCode("EUR");
        location.setLanguage("EN");
        location.setLocationStatus(locationStatus);
        location.setAddress(address);
        location.setTelephone(telephone);
        location.setLocationProfile(LocationEnums.LocationProfile.DUMMY_STORES_M_S);
        location.setLocationCategory(LocationEnums.LocationCategory.DISTRIBUTION_CENTER);
        location.setLegacyShortDesc("137");
        location.setSapSiteCode("1371");
        location.setSalesOrganisation("1000");
        location.setDistributionChannel("0");
        location.setLocationType(LocationEnums.LocationType.AMBIENT_ONLY_DC);
        locations.add(location);

        final Location location_1 = new Location();
        location_1.setLocationName("Brent Cross");
        location_1.setLocationId("0000017281945");
        location_1.setLocationDescription(LONDON);
        location_1.setLocationCategory(LocationEnums.LocationCategory.DISTRIBUTION_CENTER);
        location_1.setCurrencyCode("GBP");
        location_1.setLanguage("EN");
        location_1.setLocationStatus(locationStatus);
        location_1.setAddress(address);
        location_1.setTelephone(telephone);
        location_1.setLocationProfile(LocationEnums.LocationProfile.DUMMY_STORES_M_S);
        location_1.setLegacyShortDesc("917");
        location_1.setSapSiteCode("1379");
        location_1.setSalesOrganisation("1000");
        location_1.setDistributionChannel("0");
        location_1.setLocationType(LocationEnums.LocationType.BP_STORE);
        locations.add(location_1);

        final Location location_2 = new Location();
        location_2.setLocationName("Marble Arch");
        location_2.setLocationId("0000000198099");
        location_2.setLocationDescription(LONDON);
        location_2.setLocationCategory(LocationEnums.LocationCategory.DISTRIBUTION_CENTER);
        location_2.setCurrencyCode("INR");
        location_2.setLanguage("EN");
        location_2.setLocationStatus(locationStatus);
        location_2.setAddress(address);
        location_2.setTelephone(telephone);
        location_2.setLocationProfile(LocationEnums.LocationProfile.DUMMY_STORES_M_S);
        location_2.setLegacyShortDesc("097");
        location_2.setSapSiteCode("0974");
        location_2.setSalesOrganisation("1000");
        location_2.setDistributionChannel("0");
        location_2.setLocationType(LocationEnums.LocationType.CAFE);
        locations.add(location_2);

        final Location location_3 = new Location();
        location_3.setLocationName(DONNINGTON);
        location_3.setLocationId("0198099998900");
        location_3.setLocationDescription(LONDON);
        location_3.setLocationCategory(LocationEnums.LocationCategory.DISTRIBUTION_CENTER);
        location_3.setCurrencyCode("USD");
        location_3.setLanguage("EN");
        location_3.setLocationStatus(locationStatus);
        location_3.setAddress(address);
        location.setTelephone(telephone);
        location_3.setLocationProfile(LocationEnums.LocationProfile.DUMMY_STORES_M_S);
        location_3.setLegacyShortDesc("822");
        location_3.setSapSiteCode("1178");
        location_3.setSalesOrganisation("1000");
        location_3.setDistributionChannel("0");
        location_3.setLocationType(LocationEnums.LocationType.BP_NETHERLANDS);
        locations.add(location_3);

        return locations;
    }

    /**
     * Create a mock list of locations.
     *
     * @return List {@link Location for ui}
     */
    public static LocationTimesUI getLocationTimesUIBysapSiteCode() {


        final LocationTimesUI locationTimesUI = new LocationTimesUI();
        locationTimesUI.setSapSiteCode("0071");
        locationTimesUI.setLocationId("5012068000712");
        locationTimesUI.setLocationName("HANDFORTH");

        final List<FacilitiesUI> facilitieslist = new ArrayList<FacilitiesUI>();
        final FacilitiesUI facilities = new FacilitiesUI();
        facilities.setFacilityId("FCT_BBYCHNG");
        facilities.setFacilityName("Baby changing facilities");
        facilitieslist.add(facilities);
        locationTimesUI.setFacilities(facilitieslist);

        final List<Service> servicelist = new ArrayList<Service>();
        final Service service = new Service();
        service.setServiceId("SVC_BURCHG");
        service.setServiceName("Bureau de Change");
        servicelist.add(service);
        locationTimesUI.setServices(servicelist);

        final List<HourTypes> hourTypeslist = new ArrayList<HourTypes>();
        final HourTypes hourTypes = new HourTypes();
        hourTypes.setHourTypeId("STORE_OPEN_HOURS");
        hourTypes.setHourTypeName("Store Opening Hours");

        final List<CoreHours> coreHourslist = new ArrayList<CoreHours>();
        final CoreHours coreHours = new CoreHours();
        coreHours.setDay("Thursday");
        coreHours.setClose("08:00");
        coreHours.setOpen("22:00");
        coreHourslist.add(coreHours);
        hourTypes.setCoreHours(coreHourslist);

        final List<SpecialHours> specialHourslist = new ArrayList<SpecialHours>();
        final SpecialHours specialHours = new SpecialHours();

        specialHours.setDate("2016-05-30");
        specialHours.setName("Bank Holiday");
        specialHours.setOpenTime("08:00");
        specialHours.setState("open");
        specialHours.setCloseTime("20:00");
        specialHourslist.add(specialHours);

        hourTypes.setSpecialHours(specialHourslist);
        hourTypeslist.add(hourTypes);
        locationTimesUI.setHourTypes(hourTypeslist);


        return locationTimesUI;
    }

    /**
     * Get a list of Locations.
     *
     * @return Page<>{@link Location}
     */
    public static Page<Location> getLocations() {
        return new PageImpl<Location>(getLocationsList());
    }
}
