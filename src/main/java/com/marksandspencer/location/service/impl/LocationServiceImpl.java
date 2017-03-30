package com.marksandspencer.location.service.impl;


import com.marksandspencer.location.domain.Site;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.service.LocationService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class LocationServiceImpl implements LocationService {

	private final LocationRepository locationRepository;

	public LocationServiceImpl(final LocationRepository locationRepository) {
		this.locationRepository = locationRepository;
	}

	//@Override
	//public ArrayList<LocationListing> getLocationsListings() {
	//	return locationRepository.findAll().stream()
	//			.map(r -> new LocationListing(r.getSiteNo(), r.getName(), r.getType()))
	//			.collect(Collectors.toCollection(ArrayList::new));
	//}

	@Override
	public Site getLocationById(final String siteNo) {
		return locationRepository.findBySiteNo(siteNo);
	}

	@Override
	public Site addLocation(final Site location) {
		if (this.existsByLocationId(location.getSiteNo())) {
			throw new LocationAlreadyExistsException("The given location already exists");
		}
		save(location);
		return location;
	}

	@Override
	public Site updateLocation(final Site location) {
		if (this.existsByLocationId(location.getSiteNo())) {
			location.setSiteNo(this.getLocationById(location.getSiteNo()).getSiteNo());
			save(location);
		} else {
			throw new NoLocationFoundException("Unable to find the given Site:" + location.getSiteNo());
		}
		return location;
	}

	@Override
	public boolean existsByLocationId(final String locationId) {
		return locationRepository.findBySiteNo(locationId) != null && StringUtils.isNotEmpty(locationRepository.findBySiteNo(locationId).getSiteNo());
	}

	@Override
	public void deleteByLocationId(final String locationId) {
		locationRepository.delete(locationRepository.findBySiteNo(locationId).getSiteNo());
	}

	private void save(final Site Location) {
        locationRepository.save(Location);
    }
}
