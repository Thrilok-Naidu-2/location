package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.repository.LocationRepository;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class LocationService {

	private final LocationRepository locationRepository;

	public LocationService(final LocationRepository locationRepository) {
		this.locationRepository = locationRepository;
	}

	public ArrayList<LocationListing> getLocationsListings() {
		return locationRepository.findAll().stream()
				.map(r -> new LocationListing(r.getLocationId(), r.getName(), r.getType()))
				.collect(Collectors.toCollection(ArrayList::new));
	}

	public Location getLocationById(final String locationId) {
		return locationRepository.findByLocationId(locationId);
	}

	public Location addLocation(final Location location) {
		return save(location);
	}

	public Location updateLocation(final Location location) {
		return save(location);
	}

	public boolean existsByLocationId(final String locationId) {
		return locationRepository.findByLocationId(locationId) != null && StringUtils.isNotEmpty(locationRepository.findByLocationId(locationId).getName());
	}

    public void deleteByLocationId(final String locationId) {
	    locationRepository.delete(locationRepository.findByLocationId(locationId).getLocationId());
    }

    private Location save(final Location location) {
        return locationRepository.save(location);
    }
}
