package com.marksandspencer.location.service;


import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.exception.NoLocationTimesFoundException;
import com.marksandspencer.location.repository.LocationTimesRepository;
import com.marksandspencer.location.service.impl.LocationTimesServiceImpl;
import com.marksandspencer.location.testdata.LocationTimesTestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class LocationTimesServiceTest {

    private static final String LOCATION_ID = "5012068013798";

    @Mock
    private LocationTimesRepository locationTimesRepository;

    @InjectMocks
    @Autowired
    private LocationTimesServiceImpl locationTimesService;

    @Test
    public void shouldGetLocationTimesByLocationId() {
        LocationTimes defaultLocationTimes = LocationTimesTestDataFactory.getDefaultLocationTimes();
        String locationId = defaultLocationTimes.getLocationId();
        when(locationTimesRepository.findById(locationId)).thenReturn(Optional.of(defaultLocationTimes));
        final LocationTimes locationTimes = locationTimesService.getLocationTimesById(locationId);
        assertThat(locationTimes, equalTo(defaultLocationTimes));
    }

    @Test
    public void shouldGetNoLocationTimesExceptionForMissingTimes() {
        when(locationTimesRepository.findById(LOCATION_ID)).thenReturn(Optional.ofNullable(null));
        locationTimesService = new LocationTimesServiceImpl(locationTimesRepository);
        assertThrows(NoLocationTimesFoundException.class, () -> locationTimesService.getLocationTimesById(LOCATION_ID));
    }
}
