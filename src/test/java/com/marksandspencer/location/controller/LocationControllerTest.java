package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import com.marksandspencer.location.service.impl.LocationServiceImpl;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Test;
import org.springframework.http.MediaType;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LocationControllerTest {

	private static final String LOCATION_PATH = "/api/locations/v1/";

	private final String mockedLocationId = "1234";

	@Test
	public void shouldGetRegistryListingForJson() {
		final LocationService locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationsListings()).thenReturn(LocationFactory.getLocationList());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new LocationController(locationService))
				.when().get(LOCATION_PATH + "listing").then().statusCode(200).assertThat().body(matchesJsonSchemaInClasspath("contract/raml/get-locations-schema.json"));
	}

	@Test
	public void shouldGetRegistryListingForXml() {
		final LocationService locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationsListings()).thenReturn(LocationFactory.getLocationList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + "listing").then().statusCode(200).assertThat().body(matchesXsdInClasspath("contract/raml/get-locations-schema.xsd"));
	}

	@Test
	public void shouldGetServiceByNameForJson() {
		final LocationService locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(mockedLocationId)).thenReturn(LocationFactory.getLocation());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-locations-locationId.schema.json"));
	}

	@Test
	public void shouldGetServiceByNameForXml() {
		final LocationService locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(mockedLocationId)).thenReturn(LocationFactory.getLocation());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(200).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-locations-locationId.schema.xsd"));
	}

	@Test
	public void shouldPutService() {
		final LocationService locationService = mock(LocationServiceImpl.class);
		final Location location = LocationFactory.getLocation();
		location.setLocationId(mockedLocationId);
		when(locationService.existsByLocationId(any())).thenReturn(false);

		given().standaloneSetup(new LocationController(locationService)).contentType(ContentType.JSON)
                .body(location)
				.when().put(LOCATION_PATH + mockedLocationId)
				.then().statusCode(201);
				//.assertThat().message?
		verify(locationService, times(1)).addLocation(any());
	}

	@Test
	public void putServiceForExistingResourceShouldFail() {
		final LocationService locationService = mock(LocationServiceImpl.class);
		final Location location = LocationFactory.getLocation();
		location.setLocationId(mockedLocationId);
		doThrow(new LocationAlreadyExistsException("test message")).when(locationService).addLocation(any());

		given().standaloneSetup(new LocationController(locationService)).contentType(ContentType.JSON)
                .body(location)
				.when().put(LOCATION_PATH + mockedLocationId)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(locationService, times(1)).addLocation(any());
	}

	@Test
	public void putServiceForRequestWithNullIdShouldFail() {
		final LocationService locationService = mock(LocationServiceImpl.class);
		final Location location = LocationFactory.getLocation();
		location.setLocationId(null);
		//when(locationService.existsByLocationId(any())).thenReturn(false);

		given().standaloneSetup(new LocationController(locationService)).contentType(ContentType.JSON)
                .body(location)
				.when().put(LOCATION_PATH + mockedLocationId)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);

		//verify(locationService, never()).addLocation(any());
	}

	@Test
	public void shouldPostService() {
		final LocationService mockLocationService = mock(LocationServiceImpl.class);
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
	public void postServiceShouldFail() {
		final LocationService mockLocationService = mock(LocationServiceImpl.class);
		final Location location = LocationFactory.getLocation();
		location.setLocationId(mockedLocationId);
		doThrow(new NoLocationFoundException("test message")).when(mockLocationService.updateLocation(any()));

		given().standaloneSetup(new LocationController(mockLocationService)).contentType(ContentType.JSON)
                .body(location)
				.when().post(LOCATION_PATH + mockedLocationId)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, times(1)).updateLocation(any());
	}

	@Test
	public void shouldDeleteService() {
		final LocationService mockLocationService = mock(LocationServiceImpl.class);
		final Location location = LocationFactory.getLocation();
		location.setLocationId(mockedLocationId);
		when(mockLocationService.existsByLocationId(mockedLocationId)).thenReturn(true);
		doNothing().when(mockLocationService).deleteByLocationId(any());

		given().standaloneSetup(new LocationController(mockLocationService)).contentType(ContentType.JSON)
                .body(location)
				.when().delete(LOCATION_PATH + mockedLocationId)
				.then().statusCode(HttpStatus.SC_OK);
		verify(mockLocationService, times(1)).deleteByLocationId(any());
	}

	@Test
	public void deleteServiceForNonExistingResourceShouldFail() {
		final LocationService mockLocationService = mock(LocationServiceImpl.class);
		final Location location = LocationFactory.getLocation();
		location.setLocationId(mockedLocationId);
		when(mockLocationService.existsByLocationId(mockedLocationId)).thenReturn(false);
		doNothing().when(mockLocationService).deleteByLocationId(any());

		given().standaloneSetup(new LocationController(mockLocationService)).contentType(ContentType.JSON)
                .body(location)
				.when().delete(LOCATION_PATH + mockedLocationId)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).deleteByLocationId(any());
	}

}
