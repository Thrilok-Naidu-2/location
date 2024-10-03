package com.marksandspencer.location;

import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import com.marksandspencer.location.service.LocationTimesUIService;
import com.mongodb.MongoException;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.StringContains.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false", "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AcceptanceTest {

    @LocalServerPort
    private int port;

    private String baseUrl = "http://localhost:";

    private String locationServiceUri = "/api/locations/v1/";

    private String locationServiceUIUri = "/api/locations/v1/times/sapSiteCode/";

    private final String getLocationPath = "id/";

    private final String getLocationByLocationsId = "details";

    private final String searchUrl = "search";

    private final String mockLocationName = "Marble";

    private final String locationsIds = "ids";

    private final String sapSiteCodes = "/sapSiteCodes";

    private static final String MESSAGE = "message";

    private static final String BODY_POST_MALFORMED_PRODUCTID_JSON = "{\"sapSiteCode\": }\"X\"}";

    private static final String ERROR_MESSAGE_FOR_MALFORMED_JSON = "JSON parse error: Unexpected character ('}' (code 125))";

    private final String mockSalesOrganisation = "1000";

    private static final String LOCATIONS_LOCATION_ID = "locations.locationId";

    @MockBean(name = "locationService")
    private LocationService mockLocationService;

    @MockBean(name = "locationTimesUIService")
    private LocationTimesUIService mockLocationTimesUIService;

    private final String mockLocationId = "0000000178945";

    private final String mockSapSiteCode = "0071";

    private final String mockLocationId1 = "0000000378945";

    private final String mockLocationId2 = "0000017281945";

    private final String mockLocationId3 = "0000000198099";

    private final String mockLocationId4 = "0198099998900";

    private final String mockLocationId5 = "0000000001234";

    private final String mockLocationId6 = "0000000007845";

    private final List<String> mockLocationIds = Arrays.asList(mockLocationId1, mockLocationId2, mockLocationId3, mockLocationId4);

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private final String jsonFiller = "\",\"";

    private static final String APPLICATION_NAME_HEADER = "Application-Name";

    private static final String TEST_HEADER = "Test";

    private static final String LOCATION_SERVICE_UPDATE_URI = "/api/locations/v1/times/updateLocation/";

    private static final String LOCATION_ID = "locations.listing.content.locationId";

    private static final String LOCATION_ID_EQUAL = "?locationId=";

    private static final String SALES_ORG_EQUAL = "&salesOrganisation=";

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() throws MongoException {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }


    @Test
    public void shouldGetLocation() {
        final String path = baseUrl + port + locationServiceUri + getLocationPath + mockLocationId;
        when(mockLocationService.getLocationById(mockLocationId)).thenReturn(LocationFactory.getLocation());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body("locationId", equalTo(mockLocationId));

        verify(mockLocationService, times(1)).getLocationById(anyString());
    }

    @Test
    public void shouldGetLocations() {
        final String path = baseUrl + port + locationServiceUri + getLocationByLocationsId;
        when(mockLocationService.getLocationById(mockLocationIds)).thenReturn(LocationFactory.getLocationsList());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body("{\"locationId\":[\""
                        + mockLocationId1
                        + jsonFiller
                        + mockLocationId2
                        + jsonFiller
                        + mockLocationId3
                        + jsonFiller
                        + mockLocationId4
                        + "\"]"
                        + "\n}")
                .post(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATIONS_LOCATION_ID, equalTo(Arrays.asList(mockLocationId1, mockLocationId2, mockLocationId3, mockLocationId4)));

        verify(mockLocationService, times(1)).getLocationById(anyList());
    }

    @Test
    public void shouldSearchLocationsByLocationIdAndNameAndSalesOrganisation() {
        final String path = baseUrl + port + locationServiceUri + searchUrl + LOCATION_ID_EQUAL + mockLocationId5 + "&locationName=" + mockLocationName + SALES_ORG_EQUAL + mockSalesOrganisation;
        when(mockLocationService.searchLocations(anyString(), anyString(), anyString(), any())).thenReturn(LocationFactory.getLocationListPage());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATION_ID, equalTo(Arrays.asList(mockLocationId5, mockLocationId6)));

        verify(mockLocationService, times(1)).searchLocations(anyString(), anyString(), anyString(), any());
    }

    @Test
    public void shouldSearchLocationsByLocationId() {
        final String path = baseUrl + port + locationServiceUri + searchUrl + LOCATION_ID_EQUAL + mockLocationId5;
        when(mockLocationService.searchLocations(anyString(), any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATION_ID, equalTo(Arrays.asList(mockLocationId5, mockLocationId6)));

        verify(mockLocationService, times(1)).searchLocations(anyString(), any(), any(), any());
    }

    @Test
    public void shouldSearchLocationsByLocationName() {
        final String path = baseUrl + port + locationServiceUri + searchUrl + "?locationName=" + mockLocationName;
        when(mockLocationService.searchLocations(any(), anyString(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATION_ID, equalTo(Arrays.asList(mockLocationId5, mockLocationId6)));

        verify(mockLocationService, times(1)).searchLocations(any(), anyString(), any(), any());
    }

    @Test
    public void shouldSearchLocationsBySalesOrganisation() {
        final String path = baseUrl + port + locationServiceUri + searchUrl + "?salesOrganisation=" + mockSalesOrganisation;
        when(mockLocationService.searchLocations(any(), any(), anyString(), any())).thenReturn(LocationFactory.getLocationListPage());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATION_ID, equalTo(Arrays.asList(mockLocationId5, mockLocationId6)));

        verify(mockLocationService, times(1)).searchLocations(any(), any(), anyString(), any());
    }

    @Test
    public void shouldSearchLocationsByLocationIdAndName() {
        final String path = baseUrl + port + locationServiceUri + searchUrl + LOCATION_ID_EQUAL + mockLocationId5 + "&locationName=" + mockLocationName;
        when(mockLocationService.searchLocations(anyString(), anyString(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATION_ID, equalTo(Arrays.asList(mockLocationId5, mockLocationId6)));

        verify(mockLocationService, times(1)).searchLocations(anyString(), anyString(), any(), any());
    }

    @Test
    public void shouldSearchLocationsByLocationIdAndSalesOrganisation() {
        final String path = baseUrl + port + locationServiceUri + searchUrl + LOCATION_ID_EQUAL + mockLocationId5 + SALES_ORG_EQUAL + mockSalesOrganisation;
        when(mockLocationService.searchLocations(anyString(), any(), anyString(), any())).thenReturn(LocationFactory.getLocationListPage());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATION_ID, equalTo(Arrays.asList(mockLocationId5, mockLocationId6)));

        verify(mockLocationService, times(1)).searchLocations(anyString(), any(), anyString(), any());
    }

    @Test
    public void shouldSearchLocationsByLocationNameAndSalesOrganisation() {
        final String path = baseUrl + port + locationServiceUri + searchUrl + "?locationName=" + mockLocationName + SALES_ORG_EQUAL + mockSalesOrganisation;
        when(mockLocationService.searchLocations(any(), anyString(), anyString(), any())).thenReturn(LocationFactory.getLocationListPage());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATION_ID, equalTo(Arrays.asList(mockLocationId5, mockLocationId6)));

        verify(mockLocationService, times(1)).searchLocations(any(), anyString(), anyString(), any());
    }

    @Test
    public void shouldSearchLocations() {
        final String path = baseUrl + port + locationServiceUri + searchUrl;
        when(mockLocationService.searchLocations(any(), any(), any(), any())).thenReturn(LocationFactory.getLocationListPage());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATION_ID, equalTo(Arrays.asList(mockLocationId5, mockLocationId6)));

        verify(mockLocationService, times(1)).searchLocations(any(), any(), any(), any());
    }

    @Test
    public void shouldGetLocationFromSapSiteCode() {
        final String path = baseUrl + port + locationServiceUri + "details?sapSiteCode=6444";
        when(mockLocationService.getLocationBySapSiteCode(anyString())).thenReturn(LocationFactory.getLocation());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body("locationId", equalTo(mockLocationId));

        verify(mockLocationService, times(1)).getLocationBySapSiteCode(anyString());
    }

    @Test
    public void shouldGetLocationsFromSapSiteCode() {
        final String path = baseUrl + port + locationServiceUri + "details/sapSiteCode";
        when(mockLocationService.getLocationsBySapSiteCode(mockLocationIds)).thenReturn(LocationFactory.getLocationsList());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body("{\"sapSiteCode\":[\""
                        + mockLocationId1
                        + jsonFiller
                        + mockLocationId2
                        + jsonFiller
                        + mockLocationId3
                        + jsonFiller
                        + mockLocationId4
                        + "\"]"
                        + "\n}")
                .post(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATIONS_LOCATION_ID, equalTo(Arrays.asList(mockLocationId1, mockLocationId2, mockLocationId3, mockLocationId4)));

        verify(mockLocationService, times(1)).getLocationsBySapSiteCode(anyList());
    }

    @Test
    public void shouldGetLocationsByIds() {
        final String path = baseUrl + port + locationServiceUri + locationsIds;
        when(mockLocationService.getLocationById(mockLocationIds)).thenReturn(LocationFactory.getLocationsList());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body("{\"locationId\":[\""
                        + mockLocationId1
                        + jsonFiller
                        + mockLocationId2
                        + jsonFiller
                        + mockLocationId3
                        + jsonFiller
                        + mockLocationId4
                        + "\"]"
                        + "\n}")
                .post(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATIONS_LOCATION_ID, equalTo(Arrays.asList(mockLocationId1, mockLocationId2, mockLocationId3, mockLocationId4)));

        verify(mockLocationService, times(1)).getLocationById(anyList());
    }

    @Test
    public void shouldGetLocationsFromSapSiteCodes() {

        final String path = baseUrl + port + locationServiceUri + getLocationByLocationsId + sapSiteCodes;
        when(mockLocationService.getLocationsBySapSiteCode(mockLocationIds)).thenReturn(LocationFactory.getLocationsList());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body("{\"sapSiteCode\":[\""
                        + mockLocationId1
                        + jsonFiller
                        + mockLocationId2
                        + jsonFiller
                        + mockLocationId3
                        + jsonFiller
                        + mockLocationId4
                        + "\"]"
                        + "\n}")
                .post(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body(LOCATIONS_LOCATION_ID, equalTo(Arrays.asList(mockLocationId1, mockLocationId2, mockLocationId3, mockLocationId4)));

        verify(mockLocationService, times(1)).getLocationsBySapSiteCode(anyList());
    }


    @Test
    public void shouldGetLocationUIDataFromSapSiteCode() {
        final String path = baseUrl + port + locationServiceUIUri + "0071";
        when(mockLocationTimesUIService.getLocationTimesBysapSiteCode(anyString())).thenReturn(LocationFactory.getLocationTimesUIBysapSiteCode());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body("sapSiteCode", equalTo(mockSapSiteCode));

        verify(mockLocationTimesUIService, times(1)).getLocationTimesBysapSiteCode(anyString());
    }

    @Test
    public void shouldUpdateLocations() {
        final String path = baseUrl + port + LOCATION_SERVICE_UPDATE_URI;
        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(LocationFactory.getLocationTimesUIBysapSiteCode())
                .post(path)
                .then()
                .statusCode(HttpStatus.SC_OK);
    }

    @Test
    public void shouldThrowExceptionForMalformedJson() {
        final String path = baseUrl + port + locationServiceUri + getLocationByLocationsId + sapSiteCodes;
        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .body(BODY_POST_MALFORMED_PRODUCTID_JSON)
                .post(path).then().statusCode(HttpStatus.SC_BAD_REQUEST)
                .body(MESSAGE, containsString(ERROR_MESSAGE_FOR_MALFORMED_JSON))
                .and().body(MESSAGE, containsString("Error Reference:"));
    }

}
