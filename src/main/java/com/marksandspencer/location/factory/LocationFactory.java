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

      //  final LocationListing list_two = new LocationListing();
       // list_two.setLocationId("78945");
       // list_two.setSite("Bradford NDC");
       // list_two.setStoreTypeCode("Depot");

        listing.add(list_one);
       // listing.add(list_two);

        return listing;
    }

	/**
	 * The fields of Location with mock data added.
     * @return {@link Location}
	 */
	public static Location getLocation() {
		final Location service = new Location();
		service.setLocationId("78945");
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
}
