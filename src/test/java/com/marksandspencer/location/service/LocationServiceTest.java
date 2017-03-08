package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.repository.LocationRepository;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LocationServiceTest {

    private static final String SAP = "SAP";

    private static final String LOCATION_ID = "1234";

    private static final String V1 = "v1";

    private static final String V2 = "v2";

    private static final String V3 = "v3";

	@Test
	public void shouldGetLocationListing() {
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationService locationService = new LocationService(locationRepository);
		when(locationRepository.findAll()).thenReturn(Collections.singletonList(LocationFactory.getLocation()));

		final ArrayList<LocationListing> listing = locationService.getLocationsListings();

		assertThat(listing.size(), is(1));
		assertThat(listing.get(0).getLocationId(), is(LOCATION_ID));
		assertThat(listing.get(0).getName(), is("Marble Arch"));
		assertThat(listing.get(0).getType(), is("Store"));
	}

	@Test
	public void shouldGetLocationByLocationId() {
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationService locationService = new LocationService(locationRepository);
		when(locationRepository.findByLocationId(LOCATION_ID)).thenReturn(LocationFactory.getLocation());

		final Location location = locationService.getLocationById(LOCATION_ID);

		assertNotNull(location);
        assertThat(location.getLocationId(), is(LOCATION_ID));
        assertThat(location.getName(), is("Marble Arch"));
        assertThat(location.getType(), is("Store"));
        assertThat(location.getPostcode(), is("W1 11X"));

    }

	@Test
	public void shouldAddLocationToRepository() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationService locationService = new LocationService(locationRepository);
        when(locationRepository.save(LocationFactory.getLocation())).thenReturn(LocationFactory.getLocation());

        final Location location = locationService.addLocation(LocationFactory.getLocation());

        assertNotNull(location);
        assertThat(location.getLocationId(), is(LOCATION_ID));
        assertThat(location.getName(), is("Marble Arch"));
        assertThat(location.getType(), is("Store"));
        assertThat(location.getPostcode(), is("W1 11X"));
	}

	@Test
	public void shouldUpdateLocation() {

        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationService locationService = new LocationService(locationRepository);
        when(locationRepository.save(LocationFactory.getLocation())).thenReturn(LocationFactory.getLocation());

        final Location location = locationService.updateLocation(LocationFactory.getLocation());

        assertNotNull(location);
        assertThat(location.getLocationId(), is(LOCATION_ID));
        assertThat(location.getName(), is("Marble Arch"));
        assertThat(location.getType(), is("Store"));
        assertThat(location.getPostcode(), is("W1 11X"));

    }

	@Test
	public void shouldDeleteLocationByLocationId() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationService locationService = new LocationService(locationRepository);
        when(locationRepository.findByLocationId(LOCATION_ID)).thenReturn(LocationFactory.getLocation());

        locationService.deleteByLocationId(LOCATION_ID);

        verify(locationRepository, atLeastOnce()).delete(LOCATION_ID);
	}

	@Test
	public void shouldCheckIfLocationExistsByLocationId_IsTrue() {
	    final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationService locationService = new LocationService(locationRepository);
        when(locationRepository.findByLocationId(LOCATION_ID)).thenReturn(LocationFactory.getLocation());

        final boolean exists = locationService.existsByLocationId(LOCATION_ID);

        assertThat(exists, is(true));
    }

    @Test
    public void shouldCheckIfLocationExistsByLocationId_IsFalse() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationService locationService = new LocationService(locationRepository);
        when(locationRepository.findByLocationId("999999")).thenReturn(null);

        final boolean exists = locationService.existsByLocationId("999999");

        assertThat(exists, is(false));
    }
}
