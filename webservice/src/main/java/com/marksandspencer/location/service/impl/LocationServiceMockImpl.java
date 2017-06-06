package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LocationServiceMockImpl implements LocationService {

	@Override
	public Page<LocationListing> getLocationListing(final Pageable pageable) {
		return LocationFactory.getLocationListPage();
	}

	@Override
	public Location getLocationById(final String locationId) {
		return LocationFactory.getLocation();
	}

	@Override
	public List<Location> getLocationById(final List<String> locationId) {
		return LocationFactory.getLocationsList();
	}

	@Override
	public Location getLocationBySapSiteCode(final String sapSiteCode) {
		return LocationFactory.getLocation(); }

	@Override
	public List<Location> getLocationsBySapSiteCode(final List<String> sapSiteCode) {
		return LocationFactory.getLocationsList();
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
	public Page<LocationListing> searchLocations(final String idRegex, final String nameRegex, final Pageable pageable) {
		return LocationFactory.getLocationListPage();
	}

}
