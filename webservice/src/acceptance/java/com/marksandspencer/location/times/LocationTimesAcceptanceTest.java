package com.marksandspencer.location.times;

import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.configuration.SecurityConfig;
import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.repository.LocationTimesRepository;
import com.marksandspencer.location.testdata.LocationTimesTestDataFactory;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

import static com.marksandspencer.utils.files.FileUtils.readFile;
import static io.restassured.RestAssured.basic;
import static java.lang.String.valueOf;
import static org.junit.Assert.assertTrue;
import static org.skyscreamer.jsonassert.JSONAssert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("test")
@DirtiesContext
public class LocationTimesAcceptanceTest {

	@LocalServerPort
	private int port;

	@Autowired
	private LocationConfig locationConfig;

	@Autowired
	private LocationTimesRepository locationTimesRepository;

	private static final String LOCATION_TIMES_SERVICE_URI = "/api/locations/v1/times/";

	private static final int HTTP_CODE_OK = 200;

	private static final String CONTENT_SCHEMA_JSON = "contract/raml/responses/location-times.schema.json";

	private static final long LOCATION_ID_BASE = 1000000004396L;

	private static final String NO_TRADING_HOURS_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no-trading-hours.example.json";

	private static final String EMPTY_TRADING_HOURS_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-empty-trading-hours.example.json";

	private static final String NO_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no-exception.example.json";

	private static final String ONE_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-one-exception.example.json";

	private static final String MORE_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-more-exceptions.example.json";

	private static final String BASE_WITH_NO_TIME_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-base-with-no-time.example.json";

	private static final String NO_VALID_FROM_TO_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no-valid-from-to.example.json";

	private static final String NO_EXCEPTION_START_OR_END_TIME_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no-exception_start_or_end_time.example.json";

	private static final String FEW_DAYS_NOT_SET_IN_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-few-days-not-set-in-exception.example.json";

	private static final String NO_EXCEPTION_START_AND_END_TIME_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no-exception_start_and_end_time.example.json";

	private static final String NULL_DAYS_SET_IN_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-null_days-in-exception.example.json";

	private static final String NO_DAYS_SET_IN_EXCEPTION_FORMAT_JSON = "com/marksandspencer/location/times/get-location-times-no_days-in-exception.example.json";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	@Autowired
	private SecurityConfig securityConfig;

	private List<LocationTimes> testEntities;


	@BeforeClass
	public static void beforeClass() {
		Hystrix.reset();
	}

	@Before
	public void setup() {
		final SecurityConfig.User user = securityConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
		testEntities = new ArrayList<>();
	}

	@After
	public void tearDown() {
		locationTimesRepository.delete(testEntities);
	}

	@AfterClass
	public static void tearDownAfterClass() {
		Hystrix.reset();
	}

	@Test
	public void shouldGetLocationTimesForNoTradingHours() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoTradingHours();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(1))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, NO_TRADING_HOURS_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForEmptyTradingHours() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithEmptyTradingHours();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(2))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, EMPTY_TRADING_HOURS_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForNoException() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoException();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(3))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, NO_EXCEPTION_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForOneException() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithOneException();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(4))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, ONE_EXCEPTION_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForMoreExceptions() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithMoreExceptions();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(5))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, MORE_EXCEPTION_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForBaseWithNoTime() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoTimeInBase();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(6))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, BASE_WITH_NO_TIME_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForNoValidFromTo() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoValidFromTo();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(7))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, NO_VALID_FROM_TO_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForNoExceptionStartOrEndTime() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoExceptionStartOrEndTime();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(8))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, NO_EXCEPTION_START_OR_END_TIME_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForFewDaysNotSetInException() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithFewDaysNotSetInException();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(9))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, FEW_DAYS_NOT_SET_IN_EXCEPTION_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForNoExceptionStartAndEndTime() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoExceptionStartAndEndTime();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(10))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, NO_EXCEPTION_START_AND_END_TIME_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForNullDaysSetInException() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNullDaysSetInException();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(11))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, NULL_DAYS_SET_IN_EXCEPTION_FORMAT_JSON, testEntity);

	}

	@Test
	public void shouldGetLocationTimesForNoDaysSetInException() {
		LocationTimes testEntity = LocationTimesTestDataFactory.createLocationTimesWithNoDaysSetInException();
		createTestEntities(testEntity);
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(getSearchPath(12))
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertContentValues(blobContent, NO_DAYS_SET_IN_EXCEPTION_FORMAT_JSON, testEntity);

	}

	protected void assertContentValues(ValidatableResponse blobContent, String expectedFormat, LocationTimes testEntity) {
		assertContent(blobContent, testEntity);
		assertFormat(blobContent, expectedFormat);
	}


	private void assertContent(ValidatableResponse blobContent, LocationTimes testEntity) {
		LocationTimes locationTimes =
				blobContent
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
	private void assertFormat(ValidatableResponse blobContent, String expectedFormat) {

		String bodyJson = blobContent.extract().body().asString();

		String expectedJson = readFile(expectedFormat);

		//Only makes sense with strict. The order should not matter, why strict can be too strict, but the presence of fields does matter, therefore strict is needed.
		assertEquals(expectedJson, bodyJson, true);

	}

	private String getContentSchemaJson() {
		return CONTENT_SCHEMA_JSON;
	}

	private String getSearchPath(int orderNumber) {
		return locationConfig.getEndpoint() + ":" + port + LOCATION_TIMES_SERVICE_URI + locationId(orderNumber);
	}

	private void createTestEntities(LocationTimes testEntity) {
		locationTimesRepository.save(testEntity);
		testEntities.add(testEntity);
	}

	private static String locationId(int orderNumber) {
		return valueOf(LOCATION_ID_BASE + orderNumber);
	}


}