package com.marksandspencer.location.controller;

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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class LocationControllerTest {

	private static final String LOCATION_PATH = "/api/locations/v1/";

	private static final String getLocationPath = "id/";

	private final String mockedLocationId = "1234";

	private final String locationName = "Donnington";

	private final String urlGetByIds = "details";

	private final String getLocationsListingsPaging200SchemaJson = "contract/raml/responses/get-locations-listings-paging-200.schema.json";

	@Test
	public void shouldGetLocationListingForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationListing(anyObject() )).thenReturn(LocationFactory.getLocationListPage());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
				.when().get(LOCATION_PATH + "listing" ).then().statusCode(HttpStatus.SC_OK).assertThat()
				.body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
	}

    @Test
    public void shouldGetLocationListingSortedForJson() {
        final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
        when(locationService.getLocationListing(anyObject() )).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()))
                .when().get(LOCATION_PATH + "listing" ).then().statusCode(HttpStatus.SC_OK).assertThat()
                .body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
    }

	@Test
	public void shouldGetLocationByIdForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(mockedLocationId)).thenReturn(LocationFactory.getLocation());

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + getLocationPath + mockedLocationId).then().statusCode(HttpStatus.SC_OK).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-200.schema.json"));
	}

	@Test
	public void shouldGetLocationByIdForXml() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(mockedLocationId)).thenReturn(LocationFactory.getLocation());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new LocationController(locationService))
                .when().get(LOCATION_PATH + getLocationPath + mockedLocationId).then().statusCode(HttpStatus.SC_OK).assertThat()
                .body(matchesXsdInClasspath("contract/raml/responses/get-location-200.schema.xsd"));
	}

	@Test
	public void shouldGet404ForUnavailableLocationByLocationId() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(mockedLocationId)).thenThrow(new NoLocationFoundException("No location with location ID " + mockedLocationId + " found."));

		given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(new LocationController(locationService))
				.when().get(LOCATION_PATH + getLocationPath + mockedLocationId).then().statusCode(HttpStatus.SC_NOT_FOUND).assertThat()
				.body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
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
				.then().statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-locations-200.schema.json"));;

		verify(locationService, times(1)).getLocationById(anyList());
	}

	@Test
	public void shouldGetLocationsByLocationIdForXmlResponse() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationById(anyList())).thenReturn(LocationFactory.getLocationsList());

		given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(new LocationController(locationService)).contentType(ContentType.JSON)
				.body("{\"locationId\":[\"1\",\"2\"]"
						+ "\n}")
				.when().post(LOCATION_PATH
				+ urlGetByIds)
				.then().statusCode(200)
				.body(matchesXsdInClasspath("contract/raml/responses/get-locations-200.schema.xsd"));;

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
				.assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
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
				.assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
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
				.assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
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
				.assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
		verify(locationService, times(1)).searchLocations(null, null, pageRequest);
	}

	@Test
	public void shouldFindLocationWithSapSiteCodeForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationBySapSiteCode("6444")).thenReturn(LocationFactory.getLocation());

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)))
				.when().get(LOCATION_PATH + "details?sapSiteCode=6444")
				.then().statusCode(HttpStatus.SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-200.schema.json"));
	}

	@Test
	public void shouldGiveBadRequestforSapSiteCodeNotLength4() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);

		given().accept(MediaType.APPLICATION_JSON_VALUE)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)))
				.when().get(LOCATION_PATH + "details?sapSiteCode=64")
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
	}

	@Test
	public void shouldFindLocationsWithSapSiteCodesForJson() {
		final LocationServiceImpl locationService = mock(LocationServiceImpl.class);
		when(locationService.getLocationsBySapSiteCode(anyList())).thenReturn(LocationFactory.getLocationsList());

		given().accept(MediaType.APPLICATION_JSON_VALUE).contentType(ContentType.JSON)
				.standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)))
				.body("{\"sapSiteCode\":[\"1\",\"2\"]"
						+ "\n}")
				.when().post(LOCATION_PATH + "details/sapSiteCode")
				.then().statusCode(HttpStatus.SC_OK)
				.assertThat().body(matchesJsonSchemaInClasspath("contract/raml/responses/get-locations-200.schema.json"));
	}
}