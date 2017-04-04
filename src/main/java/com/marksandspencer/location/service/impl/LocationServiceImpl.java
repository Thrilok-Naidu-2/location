package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.service.LocationService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class LocationServiceImpl implements LocationService {

	private final LocationRepository locationRepository;

    private static final String NAME = "Name";

    private static final String TYPE = "Type";

    private static final String ASCENDING = "Asc";

	public LocationServiceImpl(final LocationRepository locationRepository) {
		this.locationRepository = locationRepository;
	}

	@Override
	public ArrayList<LocationListing> getLocationListing(final String sortBy, final String sortOrder) {
	    return getListing(sortBy, sortOrder);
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

	@Override
	public Location findByNameAndPostcode(final String name, final String postcode) {
        return locationRepository.findLocationByNameAndPostcode(name, postcode);
	}

	@Override
	public Location findByNameOrPostcode(final String name, final String postcode) {
	    return locationRepository.findByNameOrPostcode(name, postcode);
	}

    private ArrayList<LocationListing> getListing(final String sortBy, final String sortOrder) {
        if (StringUtils.isNotEmpty(sortBy)) {
            if (StringUtils.equals(sortBy, NAME)) {
                if (StringUtils.isNotEmpty(sortOrder) && StringUtils.equals(sortOrder, ASCENDING)) {
                    return getListing(locationRepository.findAllByOrderByNameAsc());
                } else {
                    return getListing(locationRepository.findAllByOrderByNameDsc());
                }
            } else if (StringUtils.equals(sortBy, TYPE)) {
                if (StringUtils.isNotEmpty(sortOrder) && StringUtils.equals(sortOrder, ASCENDING)) {
                    return getListing(locationRepository.findAllByOrderByTypeAsc());
                } else {
                    return getListing(locationRepository.findAllByOrderByTypeDsc());
                }
            } else {
                if (StringUtils.isNotEmpty(sortOrder) && StringUtils.equals(sortOrder, ASCENDING)) {
                    return getListing(locationRepository.findAllByOrderByLocationIdAsc());
                } else {
                    return getListing(locationRepository.findAllByOrderByLocationIdDsc());
                }
            }
        } else {
            return getListing(new ArrayList<>(locationRepository.findAll()));
        }
    }

    private ArrayList<LocationListing> getListing(final ArrayList<Location> locations) {
	    return locations
                .stream()
                .map(r -> new LocationListing(r.getLocationId(), r.getName(), r.getType()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private void save(final Location Location) {
        locationRepository.save(Location);
    }
}