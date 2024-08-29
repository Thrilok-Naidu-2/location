package com.marksandspencer.location;

import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationGroup;
import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.domain.location.times.ui.LocationTimesUI;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.repository.LocationGroupRepository;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.repository.LocationTimesRepository;
import com.marksandspencer.location.testdata.LocationGroupFactory;
import com.marksandspencer.location.testdata.LocationTimesTestDataFactory;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles(profiles = "dev")
public class DownstreamIntegrationTest {

    private static final String V1 = "v1/";

    private static final String DEFAULT_LOCATION_ID = LocationFactory.DEFAULT_LOCATION_ID;

    @Autowired
    private LocationTimesRepository locationTimesRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private LocationGroupRepository locationGroupRepository;

    @Autowired
    private LocationConfig locationConfig;

    @LocalServerPort
    private int port;

    private String path;

    private final String getLocationPathId = "id/";

    private final String locationTimesPath = "times/";

    private final String sapSiteCodePath = "sapSiteCode/";

    private int initialData;

    private List<Location> newlyCreatedLocations;

    private List<LocationGroup> newlyCreatedLocationGroups;

    private Location testService = buildTestService();

    private List<LocationTimes> newlyCreatedLocationTimes;

    private LocationTimes testLocationTimes = buildLocationTimesTestData();

    private LocationTimesUI testLocationTimesUI = buildLocationTimesUiTestData();

    private String mockLocationId = "0000000000001";

    private String mockLocationName = "Do";

    private String mockSalesOrganisation = "1000";

    private static final String APPLICATION_NAME_HEADER = "Application-Name";

    private static final String TEST_HEADER = "Test";

    private LocationGroup locationGroup = LocationGroupFactory.getLocationGroup();

    private Location buildTestService() {
        return LocationFactory.getLocation();
    }

    private LocationTimes buildLocationTimesTestData() {
        return LocationTimesTestDataFactory.getDefaultLocationTimes();
    }

    private LocationTimesUI buildLocationTimesUiTestData() {
        return LocationTimesTestDataFactory.getDefaultLocationTimesUI();
    }

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @BeforeEach
    public void setup() {
        path = locationConfig.getEndpoint() + ":" + port + "/api/locations/";
        newlyCreatedLocations = new ArrayList<>();

        initialData = (int) locationRepository.count();
        locationRepository.save(testService);
        newlyCreatedLocations.add(testService);

        newlyCreatedLocationTimes = new ArrayList<>();

        locationTimesRepository.save(testLocationTimes);
        newlyCreatedLocationTimes.add(testLocationTimes);

        newlyCreatedLocationGroups = new ArrayList<>();
        locationGroupRepository.save(locationGroup);
        newlyCreatedLocationGroups.add(locationGroup);
    }

    @AfterAll
    public void tearDown() {
        if (newlyCreatedLocations != null && newlyCreatedLocations.size() > 0) {
            locationRepository.deleteAll(newlyCreatedLocations);
        }

        if (newlyCreatedLocationTimes != null && newlyCreatedLocationTimes.size() > 0) {
            locationTimesRepository.deleteAll(newlyCreatedLocationTimes);
        }

        if (newlyCreatedLocationGroups != null && !newlyCreatedLocationGroups.isEmpty()) {
            locationGroupRepository.deleteAll(newlyCreatedLocationGroups);
        }
    }

    @Disabled
    @Test
    public void getsLocations() {
        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .accept(MediaType.APPLICATION_JSON_VALUE).config(relaxedValidationConfig)
                .when()
                .get(path + V1 + "listing")
                .then()
                .statusCode(200)
                .body("locations.listing.totalElements", equalTo(initialData + 1));
    }

    @Test
    public void getsLocationById() {
        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .when()
                .get(path + V1 + getLocationPathId + testService.getLocationId())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-200.schema.json"));
    }

    @Test
    public void getLocationsByLocationIds() {
        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body("{\"locationId\":[\"" + DEFAULT_LOCATION_ID + "\",\"fakeid*!_***&&&&\"]}")
                .when()
                .post(path + V1 + "details")
                .then()
                .statusCode(200)
                .body("locations.size()", equalTo(1))
                .body("locations[0].locationId", equalTo(DEFAULT_LOCATION_ID));
    }

    @Test
    public void searchLocations() {
        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .when()
                .get(path + V1 + "search?locationId=" + mockLocationId + "&locationName=" + mockLocationName)
                .then()
                .statusCode(200);
    }

    @Test
    public void searchLocationsBySalesOrganisation() {
        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .when()
                .get(path + V1 + "search?locationId=" + mockLocationId + "&locationName=" + mockLocationName + "&salesOrganisation=" + mockSalesOrganisation)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-locations-listings-paging-200.schema.json"));
    }

    @Test
    public void getLocationTimesBysapSiteCode() {
        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .when()
                .get(path + V1 + locationTimesPath + sapSiteCodePath + testLocationTimesUI.getSapSiteCode())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/location-times-ui.schema.json"));
    }


    @Test
    public void getLocationUpdate() {
        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .contentType(ContentType.JSON)
                .body(buildLocationTimesUiTestData())
                .when()
                .post(path + V1 + locationTimesPath + "updateLocation/")
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/location-times-ui.schema.json"));

    }


    @Test
    public void getLocationTimesById() {
        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .when()
                .get(path + V1 + locationTimesPath + testLocationTimes.getLocationId())
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-times-200.schema.json"));
    }

    @Test
    public void getLocationGroupById() {
        final String locationGroupId = "0000000001874";
        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .when()
                .get(path + V1 + "locationgroup/" + locationGroupId)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-group-200.example.json"));
    }

}