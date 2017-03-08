package com.marksandspencer.location.factory;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.domain.RegisteredServiceForm;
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

		service.setLocationId("1234");
		service.setName("Marble Arch");
		service.setType("Store");
		service.setPostcode("W1 11X");

		return service;
	}

	public static Location createLocation(final RegisteredServiceForm registeredServiceForm) {

		final Location service = new Location();

		// change this to the locationId
		service.setLocationId("1234");
		if (StringUtils.isNotEmpty(registeredServiceForm.getName())) {
			service.setName(registeredServiceForm.getName());
		} else {
			service.setName(("Service : " + UUID.randomUUID()));
		}
		// TODO
		service.setName(registeredServiceForm.getName());
		service.setType("Store");
		service.setPostcode(""); //setDescription(registeredServiceForm.getDescription());

		return service;
	}
}
