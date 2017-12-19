package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.exception.NoLocationTimesFoundException;
import com.marksandspencer.location.repository.LocationTimesRepository;
import com.marksandspencer.location.service.impl.LocationTimesServiceImpl;
import com.marksandspencer.location.testdata.LocationTimesTestDataFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class LocationTimesServiceTest {
	
    private static final String LOCATION_ID = "5012068013798";

	@Mock
    private LocationTimesRepository locationTimesRepository;

	@InjectMocks
	private LocationTimesServiceImpl locationTimesService;

	@Test
	public void shouldGetLocationTimesByLocationId() {
		LocationTimes defaultLocationTimes = LocationTimesTestDataFactory.getDefaultLocationTimes();
		String locationId = defaultLocationTimes.getLocationId();

		when(locationTimesRepository.findOne(locationId)).thenReturn(defaultLocationTimes);

		final LocationTimes locationTimes = locationTimesService.getLocationTimesById(locationId);

		assertThat(locationTimes, equalTo(defaultLocationTimes));
	}

	@Test(expected = NoLocationTimesFoundException.class)
	public void shouldGetNoLocationTimesExceptionForMissingTimes() {
		when(locationTimesRepository.findOne(LOCATION_ID)).thenReturn(null);
		locationTimesService.getLocationTimesById(LOCATION_ID);
	}
}
