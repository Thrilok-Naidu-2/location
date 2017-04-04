package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.service.LocationService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class LocationServiceImpl implements LocationService {

	private final LocationRepository locationRepository;

	public LocationServiceImpl(final LocationRepository locationRepository) {
		this.locationRepository = locationRepository;
	}

	@Override
	public ArrayList<LocationListing> getLocationsListings() {
		return locationRepository.findAll().stream()
				.map(r -> new LocationListing(r.getLocationId(), r.getSite(), r.getStoreTypeCode()))
				.collect(Collectors.toCollection(ArrayList::new));
	}

	@Override
	public Location getLocationById(final String locationId) {
		return locationRepository.findByLocationId(locationId);
	}

	@Override
	public Location addLocation(final Location location) {
		if (this.existsByLocationId(location.getLocationId())) {
			throw new LocationAlreadyExistsException("The given location already exists");
		}
		save(location);
		return location;
	}

	@Override
	public Location updateLocation(final Location location) {
		if (this.existsByLocationId(location.getLocationId())) {
			location.setLocationId(this.getLocationById(location.getLocationId()).getLocationId());
			save(location);
		} else {
			throw new NoLocationFoundException("Unable to find the given Location:" + location.getLocationId());
		}
		return location;
	}

	@Override
	public boolean existsByLocationId(final String locationId) {
		return locationRepository.findByLocationId(locationId) != null && StringUtils.isNotEmpty(locationRepository.findByLocationId(locationId).getLocationId());
	}

	@Override
	public void deleteByLocationId(final String locationId) {
		locationRepository.delete(locationRepository.findByLocationId(locationId).getLocationId());
	}

//	@Override
//	public ArrayList<LocationListing> getLocationsListingsSortedOnName() {
//		return getLocationListing(locationRepository.findAllByOrderByNameAsc());
//	}
//
//	@Override
//	public ArrayList<LocationListing> getLocationsListingsSortedOnType() {
//        return getLocationListing(locationRepository.findAllByOrderByTypeAsc());
//
//	}
//
//	@Override
//	public ArrayList<LocationListing> getLocationsListingsSortedOnLocationId() {
//	    return getLocationListing(locationRepository.findAllByOrderByLocationId());
//    }
//
//	@Override
//	public Location findByNameAndPostcode(final String name, final String postcode) {
//        return locationRepository.findLocationByNameAndPostcode(name, postcode);
//	}
//
//	@Override
//	public Location findByNameOrPostcode(final String name, final String postcode) {
//	    return locationRepository.findByNameOrPostcode(name, postcode);
//	}

    private ArrayList<LocationListing> getLocationListing(final ArrayList<Location> locationServices) {
		return null;
//        return locationServices
//                .stream()
//                .map(r -> new LocationListing(r.getLocationId(), r.getName(), r.getType()))
//                .collect(Collectors.toCollection(ArrayList::new));
    }

	private void save(final Location Location) {
        locationRepository.save(Location);
    }
}