package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class LocationServiceMockImpl implements LocationService {

	@Override
	public ArrayList<LocationListing> getLocationsListings() {
		return LocationFactory.getLocationList();
	}

	@Override
	public Location getLocationById(final String locationId) {
		return LocationFactory.getLocation();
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

//	@Override
//	public ArrayList<LocationListing> getLocationsListingsSortedOnName() {
//		return LocationFactory.getLocationList();
//	}
//
//	@Override
//	public ArrayList<LocationListing> getLocationsListingsSortedOnType() {
//		return LocationFactory.getLocationList();
//	}
//
//	@Override
//	public ArrayList<LocationListing> getLocationsListingsSortedOnLocationId() {
//		return LocationFactory.getLocationList();
//	}
//
//	@Override
//	public Location findByNameAndPostcode(final String name, final String postcode) {
//		return LocationFactory.getLocation();
//	}
//
//	@Override
//	public Location findByNameOrPostcode(final String name, final String postcode) {
//		return LocationFactory.getLocation();
//	}
}
