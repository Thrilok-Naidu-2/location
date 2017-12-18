package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.exception.NoLocationTimesFoundException;
import com.marksandspencer.location.repository.LocationTimesRepository;
import com.marksandspencer.location.service.impl.LocationTimesServiceImpl;
import com.marksandspencer.location.testdata.LocationTimesTestDataFactory;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class LocationTimesServiceTest {
	
    private static final String LOCATION_ID = "5012068013798";

    private static final String START = "2017-12-07T10:30:00.000";

	@Test
	public void shouldGetLocationTimesByLocationId() {
		final LocationTimesRepository locationTimesRepository = mock(LocationTimesRepository.class);
		final LocationTimesServiceImpl locationTimesService = new LocationTimesServiceImpl(locationTimesRepository);
		when(locationTimesRepository.findOne(LOCATION_ID)).thenReturn(LocationTimesTestDataFactory.getLocationTimes());

		final LocationTimes locationTimes = locationTimesService.getLocationTimesById(LOCATION_ID);

		assertNotNull(locationTimes);
        assertThat(locationTimes.getLocationId(), is(LOCATION_ID));
		assertThat(locationTimes.getTradingHours().getBase().getSunday().getStart(), is(LocalDateTime.parse(START).toLocalTime()));
	}

	@Test(expected = NoLocationTimesFoundException.class)
	public void shouldGetNoLocationTimesExceptionForMissingTimes() {
		final LocationTimesRepository locationTimesRepository = mock(LocationTimesRepository.class);
		final LocationTimesServiceImpl locationTimesService = new LocationTimesServiceImpl(locationTimesRepository);
		final String invalidLocationId = "1232068013000";
		when(locationTimesRepository.findOne(invalidLocationId)).thenThrow(new NoLocationTimesFoundException("No locationTimes with location ID " + invalidLocationId + " found."));
		final LocationTimes locationTimes = locationTimesService.getLocationTimesById(invalidLocationId);
	}

}
