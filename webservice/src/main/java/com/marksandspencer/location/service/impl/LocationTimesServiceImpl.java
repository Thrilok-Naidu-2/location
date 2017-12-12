package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.exception.NoLocationTimesFoundException;
import com.marksandspencer.location.repository.LocationTimesRepository;
import com.marksandspencer.location.service.LocationTimesService;
import org.springframework.stereotype.Service;

@Service
public class LocationTimesServiceImpl implements LocationTimesService {

	private final LocationTimesRepository locationTimesRepository;

    public LocationTimesServiceImpl(final LocationTimesRepository locationTimesRepository) {
		this.locationTimesRepository = locationTimesRepository;
	}

	@Override
	public LocationTimes getLocationTimesById(final String locationId) {
		final LocationTimes locationTimes = locationTimesRepository.findByLocationId(locationId);
		if (locationTimes == null) {
			throw new NoLocationTimesFoundException("Location Times with location id " + locationId + " could not be found.");
		}
		return locationTimes;
	}

}