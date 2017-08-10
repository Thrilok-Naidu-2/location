package com.marksandspencer.location.factory;


import com.marksandspencer.helper.date.DateParserUtils;
import com.marksandspencer.location.domain.Address;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.domain.LocationStatus;
import com.marksandspencer.location.domain.ui.LocationForm;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LocationFactory {

	public static final String DEFAULT_LOCATION_ID = "178945";

	private static final String WAREHOUSE = "Warehouse";

    private static final String LONDON = "London";

    private static final String DEPOT = "Depot";

    private static final String ACTIVE = "Active";

    /**
     * Create a mock list of locations.
     * @return List {@link LocationListing}
     */
    public static List<LocationListing> getLocationList() {

        final ArrayList<LocationListing> listing = new ArrayList<>();

        final LocationListing list_one = new LocationListing();
        list_one.setLocationId("1234");
        list_one.setName("Marble Arch");
        list_one.setDescription("Store");
        listing.add(list_one);

        final LocationListing list_two = new LocationListing();
        list_two.setLocationId("7845");
        list_two.setName("Bradford NDC");
        list_two.setDescription("Depot");
        listing.add(list_two);

        return listing;
    }

    /**
     * Create a mock page of locations.
     * @return Page {@link LocationListing}
     */
    public static Page<LocationListing> getLocationListPage() {
        return new PageImpl<LocationListing>(getLocationList());
    }

	/**
	 * The fields of Location with mock data added.
     * @return {@link Location}
	 */
	public static Location getLocation() {
		final Location location = new Location();
        location.setLocationId(DEFAULT_LOCATION_ID);
        location.setSapSiteCode(DEFAULT_LOCATION_ID);
        location.setLocationName("Donnington");
        location.setLocationCategory(Location.LocationCategory.DISTRIBUTION_CENTER);
        location.setLocationClass(DEPOT);
        location.setTelephone("01304 234 234");
        location.setLocationClosingDate(
                DateParserUtils.formatDate("199990424"));
        location.setLocationOpeningDate(
                DateParserUtils.formatDate("199990312"));
        location.setCurrencyCode("£");
        location.setLocationDescription("Manchester");
        location.setLocationProfile(Location.LocationProfile.DO_NOT_USE);
        final Address address = new Address();
        address.setAddressLine("12 Road Street");
        address.setPostcode("M2 3FG");
        address.setCountry("UK");
        address.setCity("Manchester");
        location.setAddress(address);
        final LocationStatus locationStatus = new LocationStatus();
        locationStatus.setBlockingReason("Blocked");
        locationStatus.setBlockToDate(
                DateParserUtils.formatDate("19990312"));
        locationStatus.setBlockFromDate(
                DateParserUtils.formatDate("19990213"));
        location.setLocationStatus(locationStatus);
		return location;
	}

    /**
     * The fields of Location for Listing with mock data added.
     * @return {@link Location}
     */
    public static Location getLocationForListing() {
        final Location service = new Location();
        service.setLocationId(DEFAULT_LOCATION_ID);
        service.setLocationName("Donnington");
        service.setLocationCategory(Location.LocationCategory.DISTRIBUTION_CENTER);
        service.setLocationClass(DEPOT);
        service.setLocationStatus(new LocationStatus());
        service.setLocationDescription(LONDON);
        return service;
    }

    /**
     * Create {@link Location} with a default setup.
     * @param locationForm basic location details.
     * @return {@link Location}
     */
	public static Location createLocation(final LocationForm locationForm) {
		final Location location = new Location();
		if (StringUtils.isNotEmpty(locationForm.getLocationId())) {
			location.setLocationId(locationForm.getLocationId());
		} else {
			location.setLocationId(("ID : " + UUID.randomUUID()));
		}
        location.setLocationName(locationForm.getName());
        location.setLocationDescription(locationForm.getDescription());
		location.setLocationCategory(Location.LocationCategory.DISTRIBUTION_CENTER);
		location.setCurrencyCode("EUR");
		location.setLocationClass(DEPOT);
		location.setLocationStatus(new LocationStatus());
		return location;
	}

    /**
     * Get a list of Locations.
     * @return Page<>{@link Location}
     */
    public static List<Location> getLocationsList() {
        final ArrayList<Location> locations = new ArrayList<>();

        final Address address = new Address();
        address.setAddressLine("12 Road Street");
        address.setPostcode("M2 3FG");
        address.setCountry("UK");
        address.setCity("Manchester");
        final LocationStatus locationStatus = new LocationStatus();
        locationStatus.setBlockingReason("01");

        final Location location = new Location();
        location.setLocationName("Oxford Street");
        location.setLocationId("378945");
        location.setLocationDescription(LONDON);
        location.setCurrencyCode("EUR");
        location.setLocationClass(DEPOT);
        location.setLocationStatus(locationStatus);
        location.setAddress(address);
        location.setLocationProfile(Location.LocationProfile.DUMMY_STORES_M_S);
        location.setLocationCategory(Location.LocationCategory.DISTRIBUTION_CENTER);
        locations.add(location);

        final Location location_1 = new Location();
        location_1.setLocationName("Brent Cross");
        location_1.setLocationId("17281945");
        location_1.setLocationDescription(LONDON);
        location_1.setLocationCategory(Location.LocationCategory.DISTRIBUTION_CENTER);
        location_1.setCurrencyCode("Sterling");
        location_1.setLocationClass(DEPOT);
        location_1.setLocationStatus(locationStatus);
        location_1.setAddress(address);
        location_1.setLocationProfile(Location.LocationProfile.DUMMY_STORES_M_S);
        locations.add(location_1);

        final Location location_2 = new Location();
        location_2.setLocationName("Marble Arch");
        location_2.setLocationId("198099");
        location_2.setLocationDescription(LONDON);
        location_2.setLocationCategory(Location.LocationCategory.DISTRIBUTION_CENTER);
        location_2.setCurrencyCode("Rupee");
        location_2.setLocationClass(DEPOT);
        location_2.setLocationStatus(locationStatus);
        location_2.setAddress(address);
        location_2.setLocationProfile(Location.LocationProfile.DUMMY_STORES_M_S);
        locations.add(location_2);

        final Location location_3 = new Location();
        location_3.setLocationName("Donnington");
        location_3.setLocationId("1980999989");
        location_3.setLocationDescription(LONDON);
        location_3.setLocationCategory(Location.LocationCategory.DISTRIBUTION_CENTER);
        location_3.setCurrencyCode("Dollar");
        location_3.setLocationClass(DEPOT);
        location_3.setLocationStatus(locationStatus);
        location_3.setAddress(address);
        location_3.setLocationProfile(Location.LocationProfile.DUMMY_STORES_M_S);
        locations.add(location_3);

        return locations;
    }

    /**
     * Get a list of Locations.
     * @return Page<>{@link Location}
     */
    public static Page<Location> getLocations() {
        return new PageImpl<Location>(getLocationsList());
    }
}
