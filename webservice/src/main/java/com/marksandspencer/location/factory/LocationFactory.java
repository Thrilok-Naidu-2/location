package com.marksandspencer.location.factory;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationForm;
import com.marksandspencer.location.domain.LocationList;
import com.marksandspencer.location.domain.LocationListing;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.UUID;

public class LocationFactory {

    /**
     * Create a mock list of locations.
     * @return {@link LocationList}
     */
    public static ArrayList<LocationListing> getLocationList() {

        final ArrayList<LocationListing> listing = new ArrayList<>();

        final LocationListing list_one = new LocationListing();
        list_one.setLocationId("1234");
        list_one.setSite("Donnington");
        list_one.setStoreTypeCode("Store - food");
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
		service.setSite("Donnington");
        service.setStoreTypeCode("Food - Hall");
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
        location.setSite(locationForm.getSite());
        location.setStoreTypeCode(locationForm.getStoreTypeCode());

		location.setAreaDesc("Warehouse");
		location.setDivisionId("Div-1");
		location.setCustOrderCollectionType("CollectionPoint");
		location.setChannelCode("Code - 0909");
		return location;
	}

    /**
     * Get a list of Locations.
     * @return ArrayList<>{@link Location}
     */
    public static ArrayList<Location> getLocations() {

        final ArrayList<Location> locations = new ArrayList<>();

        final Location location = new Location();
        location.setLocationId("278945");
        location.setSite("Donnington");
        location.setStoreTypeCode("Food - Hall");
        locations.add(location);

        final Location location_1 = new Location();
        location_1.setLocationId("378945");
        location_1.setSite("Oxford Street");
        location_1.setStoreTypeCode("Main - Store");
		locations.add(location_1);

        final Location location_2 = new Location();
        location_2.setLocationId("478945");
        location_2.setSite("Marble Arch");
        location_2.setStoreTypeCode("Main - Store");
		locations.add(location_2);

        final Location location_3 = new Location();
        location_3.setLocationId("578945");
        location_3.setSite("MSQ");
        location_3.setStoreTypeCode("HQ");
		locations.add(location_3);

        return locations;
    }
}
