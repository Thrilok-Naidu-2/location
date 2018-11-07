package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.service.LocationService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class LocationServiceImpl implements LocationService {

	Logger logger = LoggerFactory.getLogger(LocationServiceImpl.class);

	private final LocationRepository locationRepository;

    private static final String LOCATIONAME = "LocationName";

	private static final String LOCATIONID = "LocationId";

    private static final String ASCENDING = "Asc";

	private static final String DESCENDING = "Desc";

	public LocationServiceImpl(final LocationRepository locationRepository) {
		this.locationRepository = locationRepository;
	}

	@Override
	public Page<LocationListing> getLocationListing(final Pageable pageable) {
		final Page<Location> pageLocation =  locationRepository.findAll(pageable);
		return pageLocation.map(this::getListing);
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
		try {
			return locationRepository.findByLocationIdIn(locationId);
		} catch (Exception e) {
			logger.warn("Exception for Location Ids : {}", locationId);
			throw e;
		}
	}

	@Override
	public Location getLocationBySapSiteCode(final String sapSiteCode) {
		final Location location = locationRepository.findBySapSiteCode(sapSiteCode);
		if (location == null) {
			throw new NoLocationFoundException("Location with sapSiteCode " + sapSiteCode + " could not be found.");
		}
		return location;
	}

	@Override
	public List<Location> getLocationsBySapSiteCode(final List<String> sapSiteCodes) {
		try {
			return locationRepository.findBySapSiteCodeIn(sapSiteCodes);
		} catch (Exception e) {
			logger.warn("Exception for sapSiteCodes : {}", sapSiteCodes);
			throw e;
		}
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
			pageLocation = locationRepository.findByLocationNameAndLocationId(pageable, nameRegex, idRegex);
		} else if (StringUtils.isNotEmpty(nameRegex)) {
			pageLocation = locationRepository.findByLocationName(pageable, nameRegex);
		} else if (StringUtils.isNotEmpty(idRegex)) {
			pageLocation = locationRepository.findByLocationIdMatchesRegex(pageable, idRegex);
		} else {
			pageLocation = locationRepository.findAll(pageable);
		}

		return pageLocation.map(this::getListing);
	}

    private LocationListing getListing(final Location location) {
		LocationListing listing = new LocationListing(location.getLocationId(), location.getLocationName(), location.getLocationDescription());
		listing.setLegacyShortDesc(location.getLegacyShortDesc());
		listing.setSapSiteCode(location.getSapSiteCode());
		return listing;
    }

    private void save(final Location Location) {
        locationRepository.save(Location);
    }

}