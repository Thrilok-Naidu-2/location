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

import java.util.List;

import static com.marksandspencer.utils.files.FileUtils.readFile;
import static io.restassured.RestAssured.basic;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertThat;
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

	private final String mockLocationId = "5012068013798";

	private static final int HTTP_CODE_OK = 200;

	private static final String CONTENT_SCHEMA_JSON = "contract/raml/responses/location-times.schema.json";

	private static final String NO_TRADING_HOURS_FORMAT_JSON = "contract/raml/responses/get-location-times-no-trading-hours.example.json";

	private static final String EMPTY_TRADING_HOURS_FORMAT_JSON = "contract/raml/responses/get-location-times-empty-trading-hours.example.json";

	private static final String NO_EXCEPTION_FORMAT_JSON = "contract/raml/responses/get-location-times-no-exception-example.json";

	private static final String ONE_EXCEPTION_FORMAT_JSON = "contract/raml/responses/get-location-times-one-exception.example.json";

	private static final String MORE_EXCEPTION_FORMAT_JSON = "contract/raml/responses/get-location-times-more-exceptions.example.json";

	private static final String BASE_WITH_NO_TIME_FORMAT_JSON = "contract/raml/responses/get-location-times-base-with-no-time.example.json";

	private static final String NO_TIME_FORMAT_JSON = "contract/raml/responses/get-location-times-no-time-information.example.json";


	private static final String EXPECTED_LOCATION_TIMES_FORMAT_JSON = "contract/raml/responses/get-location-times-200.example.json";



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
		buildTestFixure();

	}

	@After
	public void tearDown() {
		locationTimesRepository.delete(testEntities);
	}

	@AfterClass
	public static void tearDownAfterClass() {
		Hystrix.reset();
	}

//	@Test
//	public void shouldGetLocationTimes() {
//		final String locationId = "1000000004399";
//		final String path = getSearchPath() + locationId;
//		ValidatableResponse blobContent =
//				RestAssured.when()
//						.get(path)
//						.then()
//						.statusCode(HTTP_CODE_OK)
//						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));
//
//		assertFormat(blobContent, EXPECTED_LOCATION_TIMES_FORMAT_JSON);
//	}

//	@Test
//	public void shouldGetLocationIdForMissingTimeInformation() {
//		when(mockLocationTimesService.getLocationTimesById(mockLocationId)).thenReturn(LocationTimesFactory.getLocationTimesWithoutTimeInfo());
//
//		RestAssuredMockMvc.given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
//				.when().get(LOCATION_PATH +  mockLocationId).then().statusCode(HttpStatus.SC_OK).assertThat()
//				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-times-200.schema.json"));
//	}


	@Test
	public void shouldGetLocationTimesForNoTradingHours() {
		final String locationId = "1000000004397";
		final String path = getSearchPath() + locationId;
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(path)
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertFormat(blobContent, NO_TRADING_HOURS_FORMAT_JSON);

	}

	@Test
	public void shouldGetLocationTimesForEmptyTradingHours() {
		final String locationId = "1000000004398";
		final String path = getSearchPath() + locationId;
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(path)
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertFormat(blobContent, EMPTY_TRADING_HOURS_FORMAT_JSON);

	}

	@Test
	public void shouldGetLocationTimesForNoException() {
		final String locationId = "1000000004399";
		final String path = getSearchPath() + locationId;
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(path)
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertFormat(blobContent, NO_EXCEPTION_FORMAT_JSON);

	}

//	@Test
//	public void shouldGetLocationTimesForOneException() {
//		final String locationId = "1000000004400";
//		final String path = getSearchPath() + locationId;
//		ValidatableResponse blobContent =
//				RestAssured.when()
//						.get(path)
//						.then()
//						.statusCode(HTTP_CODE_OK)
//						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));
//
//		assertFormat(blobContent, ONE_EXCEPTION_FORMAT_JSON);
//
//	}

//	@Test
//	public void shouldGetLocationTimesForMoreExceptions() {
//		final String locationId = "1000000004401";
//		final String path = getSearchPath() + locationId;
//		ValidatableResponse blobContent =
//				RestAssured.when()
//						.get(path)
//						.then()
//						.statusCode(HTTP_CODE_OK)
//						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));
//
//		assertFormat(blobContent, MORE_EXCEPTION_FORMAT_JSON);
//
//	}

	@Test
	public void shouldGetLocationTimesForBaseWithNoTime() {
		final String locationId = "1000000004402";
		final String path = getSearchPath() + locationId;
		ValidatableResponse blobContent =
				RestAssured.when()
						.get(path)
						.then()
						.statusCode(HTTP_CODE_OK)
						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));

		assertFormat(blobContent, NO_TIME_FORMAT_JSON);

	}

//	@Test
//	public void shouldGetLocationTimesForMissingTime() {
//		final String locationId = "1000000004403";
//		final String path = getSearchPath() + locationId;
//		ValidatableResponse blobContent =
//				RestAssured.when()
//						.get(path)
//						.then()
//						.statusCode(HTTP_CODE_OK)
//						.body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getContentSchemaJson()));
//
//		assertFormat(blobContent, NO_TIME_FORMAT_JSON);
//
//	}

	protected void assertContentValues(ValidatableResponse blobContent, String expectedFormat) {
		assertContent(blobContent);
		assertFormat(blobContent, expectedFormat);
	}


	private void assertContent(ValidatableResponse blobContent) {
		LocationTimes locationTimes =
				blobContent
						.defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
						.extract().as(LocationTimes.class);
		assertTrue(testEntities.contains(locationTimes));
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

	private void buildTestFixure() {
		final int initialData = (int) locationTimesRepository.count();
		assertThat(initialData, is(0));
		createTestEntities();
		final int newCount = (int) locationTimesRepository.count();
		assertThat(newCount, is(initialData + 12));

	}

	private String getSearchPath() {
		return locationConfig.getEndpoint() + ":" + port + LOCATION_TIMES_SERVICE_URI;
	}

	private void createTestEntities() {
		testEntities = LocationTimesTestDataFactory.createDefaultTestLocationTimes();
		locationTimesRepository.save(testEntities);
	}


}