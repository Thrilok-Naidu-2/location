package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.Site;

public interface LocationService {


	//ArrayList<LocationListing> getLocationsListings();

	Site getLocationById(final String locationId);

	Site addLocation(final Site location);

	Site updateLocation(final Site location);

	boolean existsByLocationId(final String locationId);

	void deleteByLocationId(final String locationId);

}
