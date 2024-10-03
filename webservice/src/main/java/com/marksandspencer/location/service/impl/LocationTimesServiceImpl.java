package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.exception.NoLocationTimesFoundException;
import com.marksandspencer.location.repository.LocationTimesRepository;
import com.marksandspencer.location.service.LocationTimesService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class LocationTimesServiceImpl implements LocationTimesService {

    private final LocationTimesRepository locationTimesRepository;

    public LocationTimesServiceImpl(final LocationTimesRepository locationTimesRepository) {
        this.locationTimesRepository = locationTimesRepository;
    }

    @Override
    public LocationTimes getLocationTimesById(final String locationId) {
        final Optional<LocationTimes> optionalLocationTimes = locationTimesRepository.findById(locationId);
        if (!optionalLocationTimes.isPresent()) {
            throw new NoLocationTimesFoundException("Location Times with location id " + locationId + " could not be found.");
        }
        return optionalLocationTimes.get();
    }

}