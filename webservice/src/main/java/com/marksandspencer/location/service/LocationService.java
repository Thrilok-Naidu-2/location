package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;

import java.util.ArrayList;
import java.util.List;

public interface LocationService {

	ArrayList<LocationListing> getLocationListing(final String siteRegex, final String sortBy, final String sortOrder);

	Location getLocationById(final String locationId);

	List<Location> getLocationById(List<String> locationId);

	Location addLocation(final Location location);

	Location updateLocation(final Location location);

	boolean existsByLocationId(final String locationId);

	void deleteByLocationId(final String locationId);

    Location findByLocationIdAndLocationName(String locationId, String locationName);

    Location findByLocationIdOrLocationName(String locationId, String locationName);

}
