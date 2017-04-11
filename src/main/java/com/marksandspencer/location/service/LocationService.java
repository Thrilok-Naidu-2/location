package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;

import java.util.ArrayList;

public interface LocationService {

	ArrayList<LocationListing> getLocationsListings();

	Location getLocationById(final String locationId);

	Location addLocation(final Location location);

	Location updateLocation(final Location location);

	boolean existsByLocationId(final String locationId);

	void deleteByLocationId(final String locationId);

//	ArrayList<LocationListing> getLocationsListingsSortedOnName();
//
//	ArrayList<LocationListing> getLocationsListingsSortedOnType();
//
//    ArrayList<LocationListing> getLocationsListingsSortedOnLocationId();
//
//    Location findByNameAndPostcode(String name, String postcode);
//
//    Location findByNameOrPostcode(String name, String postcode);
}
