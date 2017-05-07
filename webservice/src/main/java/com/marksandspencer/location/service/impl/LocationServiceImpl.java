package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.service.LocationService;
import org.apache.commons.lang3.StringUtils;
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
	public ArrayList<LocationListing> getLocationListing(final String regex, final String sortBy, final String sortOrder) {
	    return getListing(regex, sortBy, sortOrder);
	}

	@Override
	public Location getLocationById(final String locationId) {
		return locationRepository.findByLocationId(locationId);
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
	public Location findByLocationIdAndLocationName(final String locationId, final String locationName) {
        return locationRepository.findLocationByLocationIdAndLocationName(locationId, locationName);
	}

	@Override
	public Location findByLocationIdOrLocationName(final String locationId, final String locationName) {
	    return locationRepository.findByLocationIdOrLocationName(locationId, locationName);
	}

	private ArrayList<LocationListing> getListing(final String regex, final String sortBy, final String sortOrder) {
		if (StringUtils.isNotEmpty(regex)) {
			final ArrayList<LocationListing> listings;
			listings =  getListing(locationRepository.findByLocationNameMatchesRegexOrderByLocationNameAsc(regex));
			return sortList(listings, sortBy, sortOrder);
		} else if (StringUtils.isNotEmpty(sortBy)) {
            if (StringUtils.equalsIgnoreCase(sortBy, LOCATIONAME)) {
				if (StringUtils.isNotEmpty(sortOrder) && StringUtils.equals(sortOrder, ASCENDING)) {
					return getListing(locationRepository.findAllByOrderByLocationNameAsc());
				} else {
					return getListing(locationRepository.findAllByOrderByLocationNameDesc());
				}
			} else if (StringUtils.equalsIgnoreCase(sortBy, LOCATIONID)) {
				if (StringUtils.isNotEmpty(sortOrder) && StringUtils.equals(sortOrder, ASCENDING)) {
					return getListing(locationRepository.findAllByOrderByLocationIdAsc());
				} else {
					return getListing(locationRepository.findAllByOrderByLocationIdDesc());
				}
            } else  {
                return getListing(locationRepository.findAllByOrderByLocationNameAsc());
            }
        } else {
            return getListing(new ArrayList<>(locationRepository.findAll()));
        }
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