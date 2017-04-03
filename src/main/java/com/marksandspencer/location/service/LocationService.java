package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.Location;

public interface LocationService {


	//ArrayList<LocationListing> getLocationsListings();

	Location getLocationById(final String locationId);

	Location addLocation(final Location location);

	Location updateLocation(final Location location);

	boolean existsByLocationId(final String locationId);

	void deleteByLocationId(final String locationId);

}
