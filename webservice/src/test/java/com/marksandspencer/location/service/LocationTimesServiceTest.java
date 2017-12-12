package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.factory.LocationTimesFactory;
import com.marksandspencer.location.repository.LocationTimesRepository;
import com.marksandspencer.location.service.impl.LocationTimesServiceImpl;
import org.junit.Test;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class LocationTimesServiceTest {
	
    private static final String LOCATION_ID = "5012068013798";

    private static final String START = "10:30:00.000";

	private final String mockLocationId1 = "378945";

	private final String mockLocationId2 = "17281945";

	private final String mockLocationId3 = "198099";

	private final String mockLocationId4 = "1980999989";

	private final String mockSapSiteCode = "1234";

	private final List<String> mockSapSiteCodes =  Arrays.asList(mockSapSiteCode, mockSapSiteCode, mockSapSiteCode, mockSapSiteCode);

	private final List<String> mockLocationIds =  Arrays.asList(mockLocationId1, mockLocationId2, mockLocationId3, mockLocationId4);

	@Test
	public void shouldGetLocationTimesByLocationId() {
		final LocationTimesRepository locationTimesRepository = mock(LocationTimesRepository.class);
		final LocationTimesServiceImpl locationTimesService = new LocationTimesServiceImpl(locationTimesRepository);
		when(locationTimesRepository.findByLocationId(LOCATION_ID)).thenReturn(LocationTimesFactory.getLocationTimes());

		final LocationTimes locationTimes = locationTimesService.getLocationTimesById(LOCATION_ID);

		assertNotNull(locationTimes);
        assertThat(locationTimes.getLocationId(), is(LOCATION_ID));
        assertThat(locationTimes.getTradingHours().getBase().getSunday().getStart(), is(LocalTime.parse(START)));

	}

}
