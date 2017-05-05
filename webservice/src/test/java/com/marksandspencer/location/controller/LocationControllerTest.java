package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.impl.LocationServiceImpl;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Test;
import org.springframework.http.MediaType;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static io.restassured.module.mockmvc.matcher.RestAssuredMockMvcMatchers.matchesXsdInClasspath;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyList;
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

	private final String locationName = "Donnington";

	private final String urlGetByIds = "details";

	@Test
	public void shouldGetRegistryListingForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationListing(null, null, null )).thenReturn(LocationFactory.getLocationList());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new LocationController(locationService))
				.when().get(LOCATION_PATH + "listing" ).then().statusCode(200).assertThat()
				.body(matchesJsonSchemaInClasspath("contract/raml/get-locations-schema.json"));
	}

    @Test
    public void shouldGetRegistryListingSortedForJson() {
        final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
        when(locationService.getLocationListing(null, null, null )).thenReturn(LocationFactory.getLocationList());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + "listing" ).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-locations-schema.json"));
    }

	@Test
	public void shouldGetRegistryListingForXml() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationListing(null, null, null )).thenReturn(LocationFactory.getLocationList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + "listing").then().statusCode(200).assertThat()
				.body(matchesXsdInClasspath("contract/raml/get-locations-schema.xsd"));
	}

    @Test
    public void shouldGetRegistryListingSortedForXml() {
        final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
        when(locationService.getLocationListing(null, "Site", "Asc" )).thenReturn(LocationFactory.getLocationList());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + "listing?sortBy=Site&sortOrder=Asc" ).then().statusCode(200).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-locations-schema.xsd"));
    }

	@Test
	public void shouldGetServiceByNameForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(mockedLocationId)).thenReturn(LocationFactory.getLocation());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-locations-locationId.schema.json"));
	}

	@Test
	public void shouldGetServiceByNameForXml() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(mockedLocationId)).thenReturn(LocationFactory.getLocation());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(200).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-locations-locationId.schema.xsd"));
	}

	@Test
	public void shouldPutService() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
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
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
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
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		final Location location = LocationFactory.getLocation();
		location.setLocationId(null);
		when(locationService.existsByLocationId(any())).thenReturn(false);

		given().standaloneSetup(new LocationController(locationService)).contentType(ContentType.JSON)
                .body(location)
				.when().put(LOCATION_PATH + mockedLocationId)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);

		verify(locationService, never()).addLocation(any());
	}

	@Test
	public void shouldPostService() {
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
	public void postServiceShouldFail() {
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
	public void shouldDeleteService() {
		final LocationServiceImpl mockLocationService = mock(LocationServiceImpl.class);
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
		final LocationServiceImpl mockLocationService = mock(LocationServiceImpl.class);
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

    @Test
    public void shouldGetServiceByLocationIdAndLocationNameForJson() {
        final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
        when(locationService.findByLocationIdAndLocationName(mockedLocationId, locationName)).thenReturn(LocationFactory.getLocation());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + "idAndName/" + mockedLocationId + "/" + locationName).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-locations-locationId.schema.json"));
    }

    @Test
    public void shouldGetServiceByLocationIdAndNameForXml() {
        final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
        when(locationService.findByLocationIdAndLocationName(mockedLocationId, locationName)).thenReturn(LocationFactory.getLocation());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + "idAndName/" + mockedLocationId + "/" + locationName).then().statusCode(200).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-locations-locationId.schema.xsd"));
    }

    @Test
    public void shouldGetServiceByLocationIdOrNameForJson() {
        final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
        when(locationService.findByLocationIdOrLocationName(mockedLocationId, locationName)).thenReturn(LocationFactory.getLocation());
        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + "idOrName/" + mockedLocationId + "/" + locationName).then().statusCode(200).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/get-locations-locationId.schema.json"));
    }

    @Test
    public void shouldGetServiceByLocationIdOrLocatiooNameForXml() {
        final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
        when(locationService.findByLocationIdOrLocationName(mockedLocationId, locationName)).thenReturn(LocationFactory.getLocation());

        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + "idOrName/" + mockedLocationId + "/" + locationName).then().statusCode(200).assertThat()
                .body(matchesXsdInClasspath("contract/raml/get-locations-locationId.schema.xsd"));
    }

	@Test
	public void shouldGetLocationsByLocationId() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(anyList())).thenReturn(LocationFactory.getLocations());

		given().standaloneSetup(new LocationController(locationService)).contentType(ContentType.JSON)
				.body("{\"locationId\":[\"1\",\"2\"]"
						+ "\n}")
				.when().post(LOCATION_PATH
				+ urlGetByIds)
				.then().statusCode(200);

		verify(locationService, times(1)).getLocationById(anyList());
	}
}