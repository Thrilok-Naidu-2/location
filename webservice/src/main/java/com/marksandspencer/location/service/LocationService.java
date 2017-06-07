package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LocationService {

	Page<LocationListing> getLocationListing(final Pageable pageable);

	Location getLocationById(final String locationId);

	List<Location> getLocationById(List<String> locationId);

	Location getLocationBySapSiteCode(final String sapSiteCode);

	List<Location> getLocationsBySapSiteCode(final List<String> sapSiteCode);

	Location addLocation(final Location location);

	Location updateLocation(final Location location);

	boolean existsByLocationId(final String locationId);

	void deleteByLocationId(final String locationId);

	Page<LocationListing> searchLocations(String idRegex, String nameRegex, Pageable pageable);
}
