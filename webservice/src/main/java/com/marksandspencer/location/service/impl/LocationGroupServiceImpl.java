package com.marksandspencer.location.service.impl;

import com.marksandspencer.location.domain.LocationGroup;
import com.marksandspencer.location.repository.LocationGroupRepository;
import com.marksandspencer.location.service.LocationGroupService;
import org.springframework.stereotype.Service;


@Service
public class LocationGroupServiceImpl implements LocationGroupService {

    private LocationGroupRepository locationGroupRepository;

    public LocationGroupServiceImpl(LocationGroupRepository locationGroupRepository) {
        this.locationGroupRepository = locationGroupRepository;
    }

    @Override
    public LocationGroup getLocationGroupById(final String locationGroupId) {
        return locationGroupRepository.findByLocationGroupId(locationGroupId);
    }

}