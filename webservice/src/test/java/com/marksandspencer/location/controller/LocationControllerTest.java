package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.impl.LocationServiceImpl;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyList;
import static org.mockito.Matchers.anyObject;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LocationControllerTest {

	private static final String LOCATION_PATH = "/api/locations/v1/";

	private final String mockedLocationId = "1234";

	private final String locationName = "Donnington";

	private final String urlGetByIds = "details";

	private final String getLocations200exampleJson = "contract/raml/get-locations-200.example.json";

	@Test
	public void shouldGetLocationListingForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationListing(anyString(), anyObject() )).thenReturn(LocationFactory.getLocationListPage());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
				.when().get(LOCATION_PATH + "listing" ).then().statusCode(200).assertThat()
				.body(matchesJsonSchemaInClasspath("contract/raml/get-locations-schema.json"));
	}

    @Test
    public void shouldGetLocationListingSortedForJson() {
        final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
        when(locationService.getLocationListing(anyString(), anyObject() )).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
                .when().get(LOCATION_PATH + "listing" ).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath(getLocations200exampleJson));
    }

	@Test
	public void shouldGetLocationByIdForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(mockedLocationId)).thenReturn(LocationFactory.getLocation());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-locations-locationId.schema.json"));
	}

	@Test
	public void shouldGetLocationByIdForXml() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(mockedLocationId)).thenReturn(LocationFactory.getLocation());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(200).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-locations-locationId.schema.xsd"));
	}

	@Test
	public void shouldPostLocation() {
		final LocationServiceImpl mockLocationService = mock(LocationServiceImpl.class);
		final Location location = LocationFactory.getLocation();
		location.setLocationId(mockedLocationId);
		when(mockLocationService.existsByLocationId(mockedLocationId)).thenReturn(true);
		when(mockLocationService.getLocationById(mockedLocationId)).thenReturn(location);

		given().standaloneSetup(new LocationController(mockLocationService)).contentType(ContentType.JSON)
                .body(location)
				.when().post(LOCATION_PATH + mockedLocationId)
				.then().statusCode(HttpStatus.SC_OK);
		verify(mockLocationService, times(1)).updateLocation(any());
	}

	@Test
	public void postLocationShouldFail() {
		final LocationServiceImpl mockLocationService = mock(LocationServiceImpl.class);
		final Location location = LocationFactory.getLocation();
		location.setLocationId(mockedLocationId);
		doThrow(new NoLocationFoundException("test message")).when(mockLocationService).updateLocation(any());

		given().standaloneSetup(new LocationController(mockLocationService)).contentType(ContentType.JSON)
                .body(location)
				.when().post(LOCATION_PATH + mockedLocationId)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, times(1)).updateLocation(any());
	}

	@Test
	public void shouldGetLocationsByLocationId() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(anyList())).thenReturn(LocationFactory.getLocationsList());

		given().standaloneSetup(new LocationController(locationService)).contentType(ContentType.JSON)
				.body("{\"locationId\":[\"1\",\"2\"]"
						+ "\n}")
				.when().post(LOCATION_PATH
				+ urlGetByIds)
				.then().statusCode(200);

		verify(locationService, times(1)).getLocationById(anyList());
	}

	@Test
	public void shouldFindByLocationNameMatchesRegexAndLocationIdMatchesRegexForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		final PageRequest pageRequest = new PageRequest(0, 2);
		when(locationService.searchLocations(any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
				.when().get(LOCATION_PATH + "search?locationId=" + mockedLocationId + "&locationName=" + locationName + "&page=0&size=2")
				.then().statusCode(200)
				.assertThat().body(matchesJsonSchemaInClasspath(getLocations200exampleJson));
		verify(locationService, times(1)).searchLocations(mockedLocationId, locationName, pageRequest);
	}

	@Test
	public void shouldFindByLocationNameMatchesRegexForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		final PageRequest pageRequest = new PageRequest(0, 2);
		when(locationService.searchLocations(any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
				.when().get(LOCATION_PATH + "search?locationName=" + locationName + "&page=0&size=2")
				.then().statusCode(200)
				.assertThat().body(matchesJsonSchemaInClasspath(getLocations200exampleJson));
		verify(locationService, times(1)).searchLocations(null, locationName, pageRequest);
	}

	@Test
	public void shouldFindByLocationIdMatchesRegexForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		final PageRequest pageRequest = new PageRequest(0, 2);
		when(locationService.searchLocations(any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
				.when().get(LOCATION_PATH + "search?locationId=" + mockedLocationId + "&page=0&size=2")
				.then().statusCode(200)
				.assertThat().body(matchesJsonSchemaInClasspath(getLocations200exampleJson));
		verify(locationService, times(1)).searchLocations(mockedLocationId, null, pageRequest);
	}

	@Test
	public void shouldFindAllLocationsForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		final PageRequest pageRequest = new PageRequest(0, 2);
		when(locationService.searchLocations(any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
				.when().get(LOCATION_PATH + "search?&page=0&size=2")
				.then().statusCode(200)
				.assertThat().body(matchesJsonSchemaInClasspath(getLocations200exampleJson));
		verify(locationService, times(1)).searchLocations(null, null, pageRequest);
	}
}