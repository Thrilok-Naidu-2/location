package com.marksandspencer.location.factory;

import com.marksandspencer.location.domain.Site;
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
	 * The fields of Site with mock data added in.
	 *
	 * @return mocked location object
	 */
	public static Site getLocation() {

		final Site service = new Site();

//		service.setSiteNo("1234");
//		service.setName("Marble Arch");
//		service.setType("Store");
//		service.setPostcode("W1 11X");

		return service;
	}

	public static Site createLocation(final LocationForm locationForm) {

		final Site site = new Site();

		if (StringUtils.isNotEmpty(locationForm.getLocationId())) {
			site.setSiteNo(locationForm.getLocationId());
		} else {
			site.setSiteNo(("ID : " + UUID.randomUUID()));
		}
		//site.setName(locationForm.getName());
		//site.setType(locationForm.getType());
		//site.setPostcode("");

		return site;
	}
}
