package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.service.LocationService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LocationServiceImpl implements LocationService {

	private final LocationRepository locationRepository;

    private static final String LOCATIONAME = "LocationName";

	private static final String LOCATIONID = "LocationId";

    private static final String ASCENDING = "Asc";

	private static final String DESCENDING = "Desc";

	public LocationServiceImpl(final LocationRepository locationRepository) {
		this.locationRepository = locationRepository;
	}

	@Override
	public Page<LocationListing> getLocationListing(final String regex, final Pageable pageable) {
	    return getListing(regex, pageable);
	}

	@Override
	public Location getLocationById(final String locationId) {
		final Location location = locationRepository.findByLocationId(locationId);
		if (location == null) {
			throw new NoLocationFoundException("Location with id " + locationId + " could not be found.");
		}
		return location;
	}

	@Override
	public List<Location> getLocationById(final List<String> locationId) {
		return locationRepository.findByLocationIdIn(locationId);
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
	public Page<LocationListing> searchLocations(final String idRegex, final String nameRegex, final Pageable pageable) {
		Page<Location> pageLocation = null;
		if (StringUtils.isNotEmpty(idRegex) && StringUtils.isNotEmpty(nameRegex)) {
			pageLocation = locationRepository.findByLocationNameMatchesRegexAndLocationIdMatchesRegex(pageable, nameRegex, idRegex);
		} else if (StringUtils.isNotEmpty(nameRegex)) {
			pageLocation = locationRepository.findByLocationNameMatchesRegex(pageable, nameRegex);
		} else if (StringUtils.isNotEmpty(idRegex)) {
			pageLocation = locationRepository.findByLocationIdMatchesRegex(pageable, idRegex);
		} else {
			pageLocation = locationRepository.findAll(pageable);
		}

		return pageLocation.map(r -> new LocationListing(r.getLocationId(), r.getLocationName(), r.getLocationDescription()));
	}

	private Page<LocationListing> getListing(final String regex, final Pageable pageable) {
		Page<Location> pageLocation = null;
		if (StringUtils.isNotEmpty(regex)) {
			pageLocation = locationRepository.findByLocationNameMatchesRegex(pageable, regex);
		} else {
			pageLocation = locationRepository.findAll(pageable);
        }
		return pageLocation.map(r -> new LocationListing(r.getLocationId(), r.getLocationName(), r.getLocationDescription()));
    }

    private ArrayList<LocationListing> getListing(final ArrayList<Location> locations) {
	    return locations
                .stream()
                .map(r -> new LocationListing(r.getLocationId(), r.getLocationName(), r.getLocationDescription()))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    private void save(final Location Location) {
        locationRepository.save(Location);
    }

    private ArrayList<LocationListing> sortList(final ArrayList<LocationListing> listings, final String sortBy, final String sortOrder) {
		if (sortBy.equalsIgnoreCase(LOCATIONAME)) {
			if (!sortOrder.equalsIgnoreCase(ASCENDING)) {
				Collections.sort(listings, (l1, l2) -> l2.getName().compareTo(l1.getName()));
			}
		} else if (sortBy.equalsIgnoreCase(LOCATIONID)) {
			if (sortOrder.equalsIgnoreCase(DESCENDING)) {
				Collections.sort(listings, (l1, l2) -> l2.getLocationId().compareTo(l1.getLocationId()));
			} else if (sortOrder.equalsIgnoreCase(ASCENDING)) {
				Collections.sort(listings, (l1, l2) -> l1.getLocationId().compareTo(l2.getLocationId()));
			}

		}
		return listings;
	}
}