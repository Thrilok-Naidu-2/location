package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.Site;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import org.springframework.stereotype.Service;

@Service
public class LocationServiceMockImpl implements LocationService {

	//@Override
	//public ArrayList<LocationListing> getLocationsListings() {
	//	return LocationFactory.getLocationList();
	//}

	@Override
	public Site getLocationById(final String locationId) {
		return LocationFactory.getLocation();
	}

	@Override
	public Site addLocation(final Site location) {
		return LocationFactory.getLocation();
	}

	@Override
	public Site updateLocation(final Site location) {
		return LocationFactory.getLocation();
	}

	@Override
	public boolean existsByLocationId(final String locationId) {
		return true;
	}

	@Override
	public void deleteByLocationId(final String locationId) {

	}
}
