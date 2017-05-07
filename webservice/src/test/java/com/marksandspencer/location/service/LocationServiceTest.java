package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationListing;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.service.impl.LocationServiceImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThat;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LocationServiceTest {
	
    private static final String LOCATION_ID = "178945";

    private static final String NAME = "Donnington";

    private static final String DESCRIPTION = "London";

    private static final String CATEGORY = "Food - Hall";

	private final String mockLocationId1 = "378945";

	private final String mockLocationId2 = "17281945";

	private final String mockLocationId3 = "198099";

	private final String mockLocationId4 = "1980999989";

	private final List<String> mockLocationIds =  Arrays.asList(mockLocationId1, mockLocationId2, mockLocationId3, mockLocationId4);


	@Test
	public void shouldGetLocationListing() {
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
		when(locationRepository.findAll()).thenReturn(Collections.singletonList(LocationFactory.getLocationForListing()));

		final ArrayList<LocationListing> listing = locationService.getLocationListing(null, "", "");

		assertThat(listing.size(), is(1));
		assertThat(listing.get(0).getLocationId(), is(LOCATION_ID));
		assertThat(listing.get(0).getName(), is(NAME));
		assertThat(listing.get(0).getDescription(), is(DESCRIPTION));
	}

	@Test
	public void shouldGetLocationByLocationId() {
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
		when(locationRepository.findByLocationId(LOCATION_ID)).thenReturn(LocationFactory.getLocation());

		final Location location = locationService.getLocationById(LOCATION_ID);

		assertNotNull(location);
        assertThat(location.getLocationId(), is(LOCATION_ID));
        assertThat(location.getLocationName(), is(NAME));
        assertThat(location.getLocationCategory(), is(CATEGORY));
    }

	@Test
	public void shouldAddLocationToRepository() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        when(locationRepository.save(LocationFactory.getLocation())).thenReturn(LocationFactory.getLocation());

        final Location location = locationService.addLocation(LocationFactory.getLocation());

        assertNotNull(location);
        assertThat(location.getLocationId(), is(LOCATION_ID));
        assertThat(location.getLocationName(), is(NAME));
        assertThat(location.getLocationCategory(), is(CATEGORY));
	}

	@Test
	public void shouldUpdateLocation() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        final Location location = LocationFactory.getLocation();
        when(locationRepository.findByLocationId(LOCATION_ID)).thenReturn(location);

        locationService.updateLocation(location);
		verify(locationRepository, times(1)).save(location);
    }

	@Test
	public void shouldDeleteLocationByLocationId() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        when(locationRepository.findByLocationId(LOCATION_ID)).thenReturn(LocationFactory.getLocation());

        locationService.deleteByLocationId(LOCATION_ID);

        verify(locationRepository, atLeastOnce()).delete(LOCATION_ID);
	}

	@Test
	public void shouldCheckIfLocationExistsByLocationId_IsTrue() {
	    final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        when(locationRepository.findByLocationId(LOCATION_ID)).thenReturn(LocationFactory.getLocation());

        final boolean exists = locationService.existsByLocationId(LOCATION_ID);

        assertThat(exists, is(true));
    }

    @Test
    public void shouldCheckIfLocationExistsByLocationId_IsFalse() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        when(locationRepository.findByLocationId("999999")).thenReturn(null);

        final boolean exists = locationService.existsByLocationId("999999");

        assertThat(exists, is(false));
    }

	@Test
	public void shouldThrowLocationAlreadyExistsException() {
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
		final Location location = new Location();
		location.setLocationId(LOCATION_ID);
		when(locationRepository.findByLocationId(LOCATION_ID)).thenReturn(location);
		try {
			locationService.addLocation(location);
			fail("Expected an exception to be thrown as the service already exists" );
		} catch (LocationAlreadyExistsException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("The given location already exists"));
		}
	}

	@Test
	public void shouldThrowLocationNotFoundException() {
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
		final Location location = new Location();
		location.setLocationId(LOCATION_ID);
		when(locationRepository.findByLocationId(LOCATION_ID)).thenReturn(null);
		try {
			locationService.updateLocation(location);
			fail("Expected an exception to be thrown as unable to find the service" );
		} catch (NoLocationFoundException e) {
			assertTrue(e.getMessage().equalsIgnoreCase("Unable to find the given Location:178945"));
		}
	}

	@Test
	public void shouldGetLocationByLocationIdAndLocationName() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        when(locationRepository.findLocationByLocationIdAndLocationName(LOCATION_ID, NAME)).thenReturn(LocationFactory.getLocation());

        final Location location = locationService.findByLocationIdAndLocationName(LOCATION_ID, NAME);

        assertNotNull(location);
        assertThat(location.getLocationId(), is(LOCATION_ID));
        assertThat(location.getLocationName(), is(NAME));
        assertThat(location.getLocationCategory(), is(CATEGORY));
    }

    @Test
    public void shouldGetLocationByLocationIdOrLocationName() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        when(locationRepository.findByLocationIdOrLocationName(LOCATION_ID, NAME)).thenReturn(LocationFactory.getLocation());

        final Location location = locationService.findByLocationIdOrLocationName(LOCATION_ID, NAME);

        assertNotNull(location);
        assertThat(location.getLocationId(), is(LOCATION_ID));
        assertThat(location.getLocationName(), is(NAME));
        assertThat(location.getLocationCategory(), is(CATEGORY));
    }

    @Test
    public void shouldGetLocationListingSortByLocationNameAsc() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        when(locationRepository.findAllByOrderByLocationNameAsc()).thenReturn(LocationFactory.getLocations());

        final ArrayList<LocationListing> locationListings = locationService.getLocationListing(null, "LocationName", "Asc");

		assertEquals(4, locationListings.size());
    }

    @Test
    public void shouldGetLocationListingSortByLocationNameDsc() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        when(locationRepository.findAllByOrderByLocationNameDesc()).thenReturn(LocationFactory.getLocations());

        final ArrayList<LocationListing> locationListings = locationService.getLocationListing(null, "LocationName", "Desc");

		assertEquals(4, locationListings.size());
    }

    @Test
    public void shouldGetLocationListingSortByLocationIdAsc() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        when(locationRepository.findAllByOrderByLocationIdAsc()).thenReturn(LocationFactory.getLocations());

        final ArrayList<LocationListing> locationListings = locationService.getLocationListing(null, "LocationId", "Asc");

		assertEquals(4, locationListings.size());
    }

    @Test
    public void shouldGetLocationListingSortByLocationIdDsc() {
        final LocationRepository locationRepository = mock(LocationRepository.class);
        final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
        when(locationRepository.findAllByOrderByLocationIdDesc()).thenReturn(LocationFactory.getLocations());

        final ArrayList<LocationListing> locationListings = locationService.getLocationListing(null, "LocationId", "Desc");

		assertEquals(4, locationListings.size());
    }

    @Test
	public void shouldGetLocationListingFromRegex() {
		final String regex = "[a-z]*";
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
		when(locationRepository.findByLocationNameMatchesRegexOrderByLocationNameAsc(regex)).thenReturn(LocationFactory.getLocations());
		final ArrayList<LocationListing> locationListings = locationService.getLocationListing(regex, "", "");
		Mockito.verify(locationRepository, times(1)).findByLocationNameMatchesRegexOrderByLocationNameAsc(regex);
		assertEquals(4, locationListings.size());
	}

	@Test
	public void shouldGetLocationListingSortedByLocationNameDescFromRegex() {
		final String regex = "[a-z]*";
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
		when(locationRepository.findByLocationNameMatchesRegexOrderByLocationNameAsc(regex)).thenReturn(LocationFactory.getLocations());
		final ArrayList<LocationListing> locationListings = locationService.getLocationListing(regex, "LocationName", "Desc");
		Mockito.verify(locationRepository, times(1)).findByLocationNameMatchesRegexOrderByLocationNameAsc(regex);
		assertEquals(4, locationListings.size());
		assertEquals("Oxford Street", locationListings.get(0).getName());
		assertEquals("Brent Cross", locationListings.get(3).getName());
	}

	@Test
	public void shouldGetLocationListingSortedByLocationIdAscFromRegex() {
		final String regex = "[a-z]*";
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
		when(locationRepository.findByLocationNameMatchesRegexOrderByLocationNameAsc(regex)).thenReturn(LocationFactory.getLocations());
		final ArrayList<LocationListing> locationListings = locationService.getLocationListing(regex, "locationId", "Asc");
		Mockito.verify(locationRepository, times(1)).findByLocationNameMatchesRegexOrderByLocationNameAsc(regex);
		assertEquals(4, locationListings.size());
		assertEquals("17281945", locationListings.get(0).getLocationId());
		assertEquals("378945", locationListings.get(3).getLocationId());
	}

	@Test
	public void shouldGetLocationListingSortedByLocationIdDescFromRegex() {
		final String regex = "[a-z]*";
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
		when(locationRepository.findByLocationNameMatchesRegexOrderByLocationNameAsc(regex)).thenReturn(LocationFactory.getLocations());
		final ArrayList<LocationListing> locationListings = locationService.getLocationListing(regex, "locationId", "Desc");
		Mockito.verify(locationRepository, times(1)).findByLocationNameMatchesRegexOrderByLocationNameAsc(regex);
		assertEquals(4, locationListings.size());
		assertEquals("378945", locationListings.get(0).getLocationId());
		assertEquals("17281945", locationListings.get(3).getLocationId());
	}

	@Test
	public void shouldGetLocationsByLocationId() {
		final LocationRepository locationRepository = mock(LocationRepository.class);
		final LocationServiceImpl locationService = new LocationServiceImpl(locationRepository);
		when(locationRepository.findByLocationIdIn(mockLocationIds)).thenReturn(LocationFactory.getLocations());

		final List<Location> locationListings = locationService.getLocationById(mockLocationIds);

		assertEquals(4, locationListings.size());
	}
}
