package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.factory.LocationTimesFactory;
import com.marksandspencer.location.service.LocationTimesService;
import org.springframework.stereotype.Service;

@Service
public class LocationTimesServiceMockImpl implements LocationTimesService {

    @Override
	public LocationTimes getLocationTimesById(final String locationId) {
    	return LocationTimesFactory.getLocationTimes();
    }
}
