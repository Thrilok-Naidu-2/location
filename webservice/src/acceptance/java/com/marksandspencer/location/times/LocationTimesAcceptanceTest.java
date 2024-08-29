package com.marksandspencer.location.times;

import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.repository.LocationTimesRepository;
import com.marksandspencer.location.testdata.LocationTimesTestDataFactory;
import com.mongodb.MongoException;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.utils.files.FileUtils.readFile;
import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.skyscreamer.jsonassert.JSONAssert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This will be for checking the data itself is as expected.
 */

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false", "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class LocationTimesAcceptanceTest {

    @LocalServerPort
    private int port;

    @Autowired
    private LocationConfig locationConfig;

    @Autowired
    private LocationTimesRepository locationTimesRepository;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() throws MongoException {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    private static final String LOCATION_TIMES_SERVICE_URI = "/api/locations/v1/times/";

    private static final int HTTP_CODE_OK = 200;

    private static final String CONTENT_SCHEMA_JSON = "contract/raml/responses/location-times.schema.json";

    private static final String NO_TRADING_HOURS_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no-trading-hours.example.json";

    private static final String EMPTY_TRADING_HOURS_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-empty-trading-hours.example.json";

    private static final String NO_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no-exception.example.json";

    private static final String ONE_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-one-exception.example.json";

    private static final String MORE_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-more-exceptions.example.json";

    private static final String BASE_WITH_NO_TIME_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-base-with-no-time.example.json";

    private static final String NO_EXCEPTION_START_OR_END_TIME_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no-exception_start_or_end_time.example.json";

    private static final String FEW_DAYS_NOT_SET_IN_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-few-days-not-set-in-exception.example.json";

    private static final String NO_EXCEPTION_START_AND_END_TIME_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no-exception_start_and_end_time.example.json";

    private static final String NULL_DAYS_SET_IN_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-null_days-in-exception.example.json";

    private static final String NO_DAYS_SET_IN_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no_days-in-exception.example.json";

    private static final String APPLICATION_NAME_HEADER = "Application-Name";

    private static final String TEST_HEADER = "Test";

    private List<LocationTimes> testEntities;


    @BeforeEach
    public void setup() {
        testEntities = new ArrayList<>();
    }

    @AfterEach
    public void tearDown() {
        locationTimesRepository.deleteAll(testEntities);
    }


    @Test
    public void shouldGetLocationTimesForNoTradingHours() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoTradingHours();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, NO_TRADING_HOURS_FORMAT_JSON, testEntity);
    }

    @Test
    public void shouldGetLocationTimesForEmptyTradingHours() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithEmptyTradingHours();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, EMPTY_TRADING_HOURS_FORMAT_JSON, testEntity);
    }

    @Test
    public void shouldGetLocationTimesForNoException() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoException();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, NO_EXCEPTION_FORMAT_JSON, testEntity);
    }

    @Test
    public void shouldGetLocationTimesForOneException() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithOneException();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, ONE_EXCEPTION_FORMAT_JSON, testEntity);
    }

    @Test
    public void shouldGetLocationTimesForMoreExceptions() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithMoreExceptions();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, MORE_EXCEPTION_FORMAT_JSON, testEntity);
    }

    @Test
    public void shouldGetLocationTimesForBaseWithNoTime() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoTimeInBase();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, BASE_WITH_NO_TIME_FORMAT_JSON, testEntity);
    }

    @Test
    public void shouldGetLocationTimesForNoExceptionStartOrEndTime() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoExceptionStartOrEndTime();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, NO_EXCEPTION_START_OR_END_TIME_FORMAT_JSON, testEntity);
    }

    @Test
    public void shouldGetLocationTimesForFewDaysNotSetInException() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithFewDaysNotSetInException();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, FEW_DAYS_NOT_SET_IN_EXCEPTION_FORMAT_JSON, testEntity);
    }

    @Test
    public void shouldGetLocationTimesForNoExceptionStartAndEndTime() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoExceptionStartAndEndTime();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, NO_EXCEPTION_START_AND_END_TIME_FORMAT_JSON, testEntity);
    }

    @Test
    public void shouldGetLocationTimesForNullDaysSetInException() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNullDaysSetInException();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, NULL_DAYS_SET_IN_EXCEPTION_FORMAT_JSON, testEntity);
    }

    @Test
    public void shouldGetLocationTimesForNoDaysSetInException() throws JSONException {
        LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoDaysSetInException();

        ValidatableResponse responseContent = saveAndGetLocationTimesWithCorrectSchema(testEntity);

        assertContentValues(responseContent, NO_DAYS_SET_IN_EXCEPTION_FORMAT_JSON, testEntity);
    }

    private ValidatableResponse saveAndGetLocationTimesWithCorrectSchema(LocationTimes testEntity) {
        createTestEntities(testEntity);
        return getLocationTimesWithCorrectSchema(testEntity.getLocationId());
    }

    private ValidatableResponse getLocationTimesWithCorrectSchema(String locationId) {
        return given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .when()
                .get(getUrl(locationId))
                .then()
                .statusCode(HTTP_CODE_OK)
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));
    }

    private void assertContentValues(ValidatableResponse responseContent, String expectedFormat, LocationTimes testEntity) throws JSONException {
        assertContent(responseContent, testEntity);
        assertFormat(responseContent, expectedFormat);
    }

    private void assertContent(ValidatableResponse responseContent, LocationTimes testEntity) {
        LocationTimes locationTimes =
                responseContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(LocationTimes.class);
        assertTrue(testEntity.equals(locationTimes));
    }

    /**
     * This test is additional to #assertContent(). Its aim is to validate the fields and values sent back to the client
     * because it can happen different ways even if all cases valid according to the schema.
     * This test also validates the content but less flexible and more difficult to maintain than #assertContent(). Therefore #assertContent() is considered as the primary
     * test for content. This test is considered a "nice to have" test and should be maintained as long as reasonable.
     */
    private void assertFormat(ValidatableResponse responseContent, String expectedFormat) throws JSONException {

        String bodyJson = responseContent.extract().body().asString();

        String expectedJson = readFile(expectedFormat);

        //Only makes sense with strict. The order should not matter, why strict can be too strict, but the presence of fields does matter, therefore strict is needed.
        assertEquals(expectedJson, bodyJson, true);

    }

    private String getContentSchemaJson() {
        return CONTENT_SCHEMA_JSON;
    }

    private String getUrl(String locationId) {
        return locationConfig.getEndpoint() + ":" + port + LOCATION_TIMES_SERVICE_URI + locationId;
    }

    private void createTestEntities(LocationTimes testEntity) {
        locationTimesRepository.save(testEntity);
        testEntities.add(testEntity);
    }

}