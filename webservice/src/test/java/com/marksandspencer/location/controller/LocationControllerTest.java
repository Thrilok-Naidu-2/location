package com.marksandspencer.location.controller;

import com.marksandspencer.location.exception.NoLocationFoundException;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.handler.exception.RestResponseEntityExceptionHandler;
import com.marksandspencer.location.service.LocationService;
import com.marksandspencer.location.service.impl.LocationServiceImpl;
import com.marksandspencer.location.utils.CommonUtils;
import com.mongodb.MongoException;
import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.setup.StandaloneMockMvcBuilder;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class LocationControllerTest {

    private static final String LOCATION_PATH = "/api/locations/v1/";

    private static final String getLocationPathId = "id/";

    private static final String getLocationPathName = "name/";

    private static final int MAXIMUM_POST_ELEMENTS = 100;

    public static final String CONTRACT_RAML_RESPONSES_GET_LOCATIONS_200_SCHEMA_JSON = "contract/raml/responses/get-locations-200.schema.json";

    public static final String NEW_LINE = "\n}";

    private final String mockedLocationId = "000000001234";

    private final String locationName = "Donnington";

    private final String salesOrganisation = "6060";

    private final String pageRequestPageAndSize = "&page=0&size=2";

    private final String urlGetByIds = "details";

    private final String listing = "listing";

    private final String message = "message";

    private final String getLocationsListingsPaging200SchemaJson = "contract/raml/responses/get-locations-listings-paging-200.schema.json";

    private LocationService locationService;

    private StandaloneMockMvcBuilder mockMvcBuilder;

    @BeforeEach
    public void setup() {
        locationService = mock(LocationServiceImpl.class);
        mockMvcBuilder = MockMvcBuilders.standaloneSetup(new LocationController(locationService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);
    }

    @Test
    public void shouldGetLocationListingForJson() {
        when(locationService.getLocationListing(any())).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + listing).then().statusCode(HttpStatus.SC_OK).assertThat()
                .body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
    }

    @Test
    public void shouldGetBadRequestForPageSizeExceedingMaxLimitForGetAllLocations() {

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .queryParam("size", "2000")
                .when().get(LOCATION_PATH + listing).then().statusCode(HttpStatus.SC_BAD_REQUEST);
    }

    @Test
    public void shouldGetLocationListingSortedForJson() {
        when(locationService.getLocationListing(any())).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + listing).then().statusCode(HttpStatus.SC_OK).assertThat()
                .body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
    }

    @Test
    public void shouldGetLocationByIdForJson() {
        when(locationService.getLocationById(mockedLocationId)).thenReturn(LocationFactory.getLocation());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + getLocationPathId + mockedLocationId).then().statusCode(HttpStatus.SC_OK).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-200.schema.json"));
    }

    @Test
    public void shouldGetNotAcceptableForGetLocationByIdForXml() {
        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + getLocationPathId + mockedLocationId).then().statusCode(HttpStatus.SC_NOT_ACCEPTABLE);
    }

    @Test
    public void shouldGet404ForUnavailableProductByProductId() {
        when(locationService.getLocationById(mockedLocationId)).thenThrow(new NoLocationFoundException("No location with location ID " + mockedLocationId + " found."));

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + getLocationPathId + mockedLocationId).then().statusCode(HttpStatus.SC_NOT_FOUND).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }

    @Test
    public void shouldGetLocationsByLocationId() {
        when(locationService.getLocationById(anyList())).thenReturn(LocationFactory.getLocationsList());

        given().standaloneSetup(mockMvcBuilder).contentType(ContentType.JSON)
                .body("{\"locationId\":[\"1\",\"2\"]"
                        + NEW_LINE)
                .when().post(LOCATION_PATH
                        + urlGetByIds)
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_LOCATIONS_200_SCHEMA_JSON));

        verify(locationService, times(1)).getLocationById(anyList());
    }

    @Test
    public void shouldGetLocationsByLocationIdWithNewUri() {
        when(locationService.getLocationById(anyList())).thenReturn(LocationFactory.getLocationsList());

        given().standaloneSetup(mockMvcBuilder).contentType(ContentType.JSON)
                .body("{\"locationId\":[\"1\",\"2\"]"
                        + NEW_LINE)
                .when().post(LOCATION_PATH
                        + "ids")
                .then().statusCode(200)
                .body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_LOCATIONS_200_SCHEMA_JSON));

        verify(locationService, times(1)).getLocationById(anyList());
    }

    @Test
    public void shouldGetNotAcceptableForGetLocationsByLocationIdForXmlResponse() {
        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(mockMvcBuilder).contentType(ContentType.JSON)
                .body("{\"locationId\":[\"1\",\"2\"]"
                        + NEW_LINE)
                .when().post(LOCATION_PATH
                        + urlGetByIds)
                .then().statusCode(HttpStatus.SC_NOT_ACCEPTABLE);

    }

    @Test
    public void shouldGetBadRequestForPostingTooManyLocationIds() {
        final String locationIds = CommonUtils.generateJsonList(getInvalidNumberOfPostElements());
        given()
                .standaloneSetup(mockMvcBuilder)
                .contentType(ContentType.JSON)
                .body("{\"locationId\":" + locationIds + "}")
                .when()
                .post(LOCATION_PATH + urlGetByIds)
                .then()
                .statusCode(HttpStatus.SC_BAD_REQUEST);
    }

    @Test
    public void shouldFindByLocationNameMatchesRegexAndLocationIdMatchesRegexForJson() {
        final PageRequest pageRequest = PageRequest.of(0, 2);
        when(locationService.searchLocations(any(), any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + "search?locationId=" + mockedLocationId + "&locationName=" + locationName + "&page=0&size=2")
                .then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
        verify(locationService, times(1)).searchLocations(mockedLocationId, locationName, null, pageRequest);
    }


    @Test
    public void shouldGetBadRequestForPageSizeExceedingMaxLimitForSearchLocations() {

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder).queryParam("size", "2000")
                .when().get(LOCATION_PATH + "search?locationId=" + mockedLocationId + "&locationName=")
                .then().statusCode(HttpStatus.SC_BAD_REQUEST);

    }


    @Test
    public void shouldFindByLocationNameMatchesRegexForJson() {
        final PageRequest pageRequest = PageRequest.of(0, 2);
        when(locationService.searchLocations(any(), any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + "search?locationName=" + locationName + "&page=0&size=2")
                .then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
        verify(locationService, times(1)).searchLocations(null, locationName, null, pageRequest);
    }

    @Test
    public void shouldFindByLocationIdMatchesRegexForJson() {
        final PageRequest pageRequest = PageRequest.of(0, 2);
        when(locationService.searchLocations(any(), any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + "search?locationId=" + mockedLocationId + "&page=0&size=2")
                .then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
        verify(locationService, times(1)).searchLocations(mockedLocationId, null, null, pageRequest);
    }

    @Test
    public void shouldFindBySalesOrganisationMatchesRegexForJson() {
        final PageRequest pageRequest = PageRequest.of(0, 2);
        when(locationService.searchLocations(any(), any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + "search?salesOrganisation=" + salesOrganisation + pageRequestPageAndSize)
                .then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
        verify(locationService, times(1)).searchLocations(null, null, salesOrganisation, pageRequest);
    }

    @Test
    public void shouldFindByLocationIdAndSalesOrganisationMatchesRegexForJson() {
        final PageRequest pageRequest = PageRequest.of(0, 2);
        when(locationService.searchLocations(any(), any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + "search?locationId=" + mockedLocationId + "&salesOrganisation=" + salesOrganisation + pageRequestPageAndSize)
                .then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
        verify(locationService, times(1)).searchLocations(mockedLocationId, null, salesOrganisation, pageRequest);
    }

    @Test
    public void shouldFindByLocationNameAndSalesOrganisationMatchesRegexForJson() {
        final PageRequest pageRequest = PageRequest.of(0, 2);
        when(locationService.searchLocations(any(), any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + "search?locationName=" + locationName + "&salesOrganisation=" + salesOrganisation + pageRequestPageAndSize)
                .then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
        verify(locationService, times(1)).searchLocations(null, locationName, salesOrganisation, pageRequest);
    }

    @Test
    public void shouldFindByLocationIdAndLocationNameAndSalesOrganisationMatchesRegexForJson() {
        final PageRequest pageRequest = PageRequest.of(0, 2);
        when(locationService.searchLocations(any(), any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + "search?locationId=" + mockedLocationId + "&locationName=" + locationName + "&salesOrganisation=" + salesOrganisation + pageRequestPageAndSize)
                .then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
        verify(locationService, times(1)).searchLocations(mockedLocationId, locationName, salesOrganisation, pageRequest);
    }

    @Test
    public void shouldFindAllLocationsForJson() {
        final PageRequest pageRequest = PageRequest.of(0, 2);
        when(locationService.searchLocations(any(), any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + "search?&page=0&size=2")
                .then().statusCode(200)
                .assertThat().body(matchesJsonSchemaInClasspath(getLocationsListingsPaging200SchemaJson));
        verify(locationService, times(1)).searchLocations(null, null, null, pageRequest);
    }

    @Test
    public void shouldFindLocationWithSapSiteCodeForJson() {
        when(locationService.getLocationBySapSiteCode("6444")).thenReturn(LocationFactory.getLocation());

        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + "details?sapSiteCode=6444")
                .then().statusCode(HttpStatus.SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-200.schema.json"));
    }

    @Test
    public void shouldGiveBadRequestforSapSiteCodeNotLength4() {
        given().accept(MediaType.APPLICATION_JSON_VALUE)
                .standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + "details?sapSiteCode=64")
                .then().statusCode(HttpStatus.SC_BAD_REQUEST);
    }

    @Test
    public void shouldFindLocationsWithSapSiteCodesForJson() {
        when(locationService.getLocationsBySapSiteCode(anyList())).thenReturn(LocationFactory.getLocationsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE).contentType(ContentType.JSON)
                .standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)))
                .body("{\"sapSiteCode\":[\"1\",\"2\"]"
                        + NEW_LINE)
                .when().post(LOCATION_PATH + "details/sapSiteCode")
                .then().statusCode(HttpStatus.SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_LOCATIONS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldFindLocationsWithSapSiteCodesWithNewUri() {
        when(locationService.getLocationsBySapSiteCode(anyList())).thenReturn(LocationFactory.getLocationsList());

        given().accept(MediaType.APPLICATION_JSON_VALUE).contentType(ContentType.JSON)
                .standaloneSetup(MockMvcBuilders.standaloneSetup(new LocationController(locationService)))
                .body("{\"sapSiteCode\":[\"1\",\"2\"]"
                        + NEW_LINE)
                .when().post(LOCATION_PATH + "details/sapSiteCodes")
                .then().statusCode(HttpStatus.SC_OK)
                .assertThat().body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_LOCATIONS_200_SCHEMA_JSON));
    }

    @Test
    public void shouldGiveBadRequestForPostingTooManySapSiteCodes() {
        final String sapSiteCodes = CommonUtils.generateJsonList(getInvalidNumberOfPostElements());
        given()
                .accept(MediaType.APPLICATION_JSON_VALUE).contentType(ContentType.JSON)
                .standaloneSetup(mockMvcBuilder)
                .body("{\"sapSiteCode\":" + sapSiteCodes + "}")
                .when()
                .post(LOCATION_PATH + "details/sapSiteCode")
                .then()
                .statusCode(HttpStatus.SC_BAD_REQUEST);

    }

    @Test
    public void shouldGetGenericInternalServerErrorFromCustomExceptionHandler() {
        String errorMessage = "test error message that should be hidden from client but logged";
        when(locationService.getLocationListing(any())).thenThrow(new MongoException(errorMessage));


        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + listing).then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"))
                .and().body(message, containsString(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase()))
                .and().body(message, not(containsString(errorMessage)));
    }

    @Test
    public void shouldGetErrorFromResponseEntityExceptionHandler() {
        when(locationService.getLocationListing(any())).thenThrow(new AsyncRequestTimeoutException());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + listing).then().statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE)
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"))
                .and().body(message, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()))
        ;
    }

    @Test
    public void shouldGetErrorWithDetailFromCustomExceptionHandler() {
        String errorMessage = "test error message that should be returned to client in body";
        when(locationService.getLocationListing(any())).thenThrow(new NoLocationFoundException(errorMessage));

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + listing).then().statusCode(HttpStatus.SC_NOT_FOUND).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"))
                .assertThat().body(message, containsString("Error Reference"))
                .and().body(message, containsString(errorMessage));
    }

    private int getInvalidNumberOfPostElements() {
        return MAXIMUM_POST_ELEMENTS + 1;
    }

}