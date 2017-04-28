package com.marksandspencer.location.factory;


import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationForm;
import com.marksandspencer.location.domain.LocationListing;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.UUID;

public class LocationFactory {

    private static final String WAREHOUSE = "Warehouse";

    private static final String LONDON = "London";

    private static final String DEPOT = "Depot";

    private static final String ACTIVE = "Active";

    /**
     * Create a mock list of locations.
     * @return {@link LocationListing}
     */
    public static ArrayList<LocationListing> getLocationList() {

        final ArrayList<LocationListing> listing = new ArrayList<>();

        final LocationListing list_one = new LocationListing();
        list_one.setLocationId("1234");
        list_one.setName("Donnington");
        list_one.setDescription("Store - food");
        listing.add(list_one);
        return listing;
    }

	/**
	 * The fields of Location with mock data added.
     * @return {@link Location}
	 */
	public static Location getLocation() {
		final Location service = new Location();
		service.setLocationId("178945");
		service.setLocationName("Donnington");
        service.setLocationCategory("Food - Hall");
        service.setLocationClass(DEPOT);
        service.setLocationStatus(ACTIVE);
		return service;
	}

    /**
     * The fields of Location for Listing with mock data added.
     * @return {@link Location}
     */
    public static Location getLocationForListing() {
        final Location service = new Location();
        service.setLocationId("178945");
        service.setLocationName("Donnington");
        service.setLocationCategory("Food - Hall");
        service.setLocationClass(DEPOT);
        service.setLocationStatus(ACTIVE);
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
		location.setLocationCategory(WAREHOUSE);
		location.setCurrencyCode("EUR");
		location.setLocationClass(DEPOT);
		location.setLocationStatus(ACTIVE);
		return location;
	}

    /**
     * Get a list of Locations.
     * @return ArrayList<>{@link Location}
     */
    public static ArrayList<Location> getLocations() {
        final ArrayList<Location> locations = new ArrayList<>();

        final Location location = new Location();
        location.setLocationName("Oxford Street");
        location.setLocationId("378945");
        location.setLocationDescription(LONDON);
        location.setLocationCategory(WAREHOUSE);
        location.setCurrencyCode("EUR");
        location.setLocationClass(DEPOT);
        location.setLocationStatus(ACTIVE);
        locations.add(location);

        final Location location_1 = new Location();
        location_1.setLocationName("Brent Cross");
        location_1.setLocationId("17281945");
        location_1.setLocationDescription(LONDON);
        location_1.setLocationCategory(WAREHOUSE);
        location_1.setCurrencyCode("Sterling");
        location_1.setLocationClass(DEPOT);
        location_1.setLocationStatus(ACTIVE);
		locations.add(location_1);

        final Location location_2 = new Location();
        location_2.setLocationName("Marble Arch");
        location_2.setLocationId("198099");
        location_2.setLocationDescription(LONDON);
        location_2.setLocationCategory(WAREHOUSE);
        location_2.setCurrencyCode("Rupee");
        location_2.setLocationClass(DEPOT);
        location_2.setLocationStatus(ACTIVE);
		locations.add(location_2);

        final Location location_3 = new Location();
        location_3.setLocationName("Donnington");
        location_3.setLocationId("1980999989");
        location_3.setLocationDescription(LONDON);
        location_3.setLocationCategory(WAREHOUSE);
        location_3.setCurrencyCode("Dollar");
        location_3.setLocationClass(DEPOT);
        location_3.setLocationStatus(ACTIVE);
		locations.add(location_3);

        return locations;
    }
}
