package com.marksandspencer.location.factory;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationForm;
import com.marksandspencer.location.domain.LocationListing;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.UUID;


public class LocationFactory {

	/**
	 * Create a mock list of locations.
	 *
	 * @return list of mocked services
	 */
	public static ArrayList<LocationListing> getLocationList() {

		final ArrayList<LocationListing> locationList = new ArrayList<LocationListing>();

		final LocationListing list_one = new LocationListing();
		list_one.setLocationId("1234");
		list_one.setName("Marble Arch");
		list_one.setType("Store");

		final LocationListing list_two = new LocationListing();
		list_two.setLocationId("78945");
		list_two.setName("Bradford NDC");
		list_two.setType("Depot");

		locationList.add(list_one);
		locationList.add(list_two);

		return locationList;
	}

	/**
	 * The fields of Location with mock data added in.
	 *
	 * @return mocked location object
	 */
	public static Location getLocation() {

		final Location service = new Location();

//		service.setLocationId("1234");
//		service.setName("Marble Arch");
//		service.setType("Store");
//		service.setPostcode("W1 11X");

		return service;
	}

	public static Location createLocation(final LocationForm locationForm) {

		final Location location = new Location();

		if (StringUtils.isNotEmpty(locationForm.getLocationId())) {
			location.setLocationId(locationForm.getLocationId());
		} else {
			location.setLocationId(("ID : " + UUID.randomUUID()));
		}
		//location.setName(locationForm.getName());
		//location.setType(locationForm.getType());
		//location.setPostcode("");

		return location;
	}
}
