package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class LocationServiceMockImpl implements LocationService {

	@Override
	public ArrayList<LocationListing> getLocationListing(final String regex, final String sortBy, final String sortOrder) {
		return LocationFactory.getLocationList();
	}

	@Override
	public Location getLocationById(final String locationId) {
		return LocationFactory.getLocation();
	}

	@Override
	public List<Location> getLocationById(final List<String> locationId) {
		return LocationFactory.getLocations();
	}

	@Override
	public Location addLocation(final Location location) {
		return LocationFactory.getLocation();
	}

	@Override
	public Location updateLocation(final Location location) {
		return LocationFactory.getLocation();
	}

	@Override
	public boolean existsByLocationId(final String locationId) {
		return true;
	}

	@Override
	public void deleteByLocationId(final String locationId) {}

	@Override
	public Location findByLocationIdAndLocationName(final String id, final String locationName) {
		return LocationFactory.getLocation();
	}

	@Override
	public Location findByLocationIdOrLocationName(final String id, final String locationName) {
		return LocationFactory.getLocation();
	}
}
