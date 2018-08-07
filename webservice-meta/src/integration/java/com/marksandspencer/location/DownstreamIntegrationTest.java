package com.marksandspencer.location;

import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.configuration.UserConfig;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationIntegrityData;
import com.marksandspencer.location.factory.LocationMetaFactory;
import com.marksandspencer.location.repository.LocationIntegrityDataRepository;
import com.marksandspencer.location.repository.LocationRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.apache.http.HttpStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class DownstreamIntegrationTest {

	private static final String V1 = "v1/";

	private static final String COUNT_PATH = "/count/";

	private static final String DATA_INTEGRITY_PATH = "/data/integrity/";

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";

	private static final String APPLICATION_NAME_HEADER = "Application-Name";

	private static final String TEST_HEADER = "Test";

	@Autowired
	private LocationRepository locationRepository;

	@Autowired
	private LocationIntegrityDataRepository locationIntegrityDataRepository;


	@Autowired
	private LocationConfig locationConfig;

	@Autowired
	private UserConfig userConfig;

	@Autowired
	private MongoTemplate mongoTemplate;

	@LocalServerPort
	private int port;

	private String path;

	private int initialData;

	private List<Location> newlyCreatedLocations;

	private List<LocationIntegrityData> locationIntegrityData;

	private LocationIntegrityData testLocationIntegrityData = buildTestIntegrityData();

	private LocationIntegrityData buildTestIntegrityData() {
		return LocationMetaFactory.getLocationIntegrityData();
	}

	private Location testLocation = buildTestLocation();

	private Location buildTestLocation() {
		return LocationMetaFactory.getLocation();
	}

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";
	
	private static final String CONTRACT_RAML_RESPONSES_GET_LOCATION_INTEGRITY_DATA_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-location-integrity-data-200.schema.json";

	public static final String QUERY_PARAM_FROMDATE = "fromDate";

	public static final String QUERY_PARAM_TODATE = "toDate";

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		path = locationConfig.getEndpoint() + ":" + port + "/api/meta/v1";
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
		newlyCreatedLocations = new ArrayList<>();

		initialData = (int) locationRepository.count();
		locationRepository.save(testLocation);
		newlyCreatedLocations.add(testLocation);

		locationIntegrityData = new ArrayList<>();
		locationIntegrityData.add(testLocationIntegrityData);
		locationIntegrityDataRepository.save(locationIntegrityData);
	}

	@After
	public void tearDown() {
		if (newlyCreatedLocations != null && newlyCreatedLocations.size() > 0) {
			locationRepository.delete(newlyCreatedLocations);
		}
	}

	@Test
	public void getLocationsCount() {
		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
		.when()
				.get(path + COUNT_PATH)
		.then()
				.statusCode(200)
				.body("count", equalTo(initialData + newlyCreatedLocations.size()));
	}


	@Test
	public void shouldGetLocationIntegrityDataListForDateRange() {
		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
		.when()
				.get(path + DATA_INTEGRITY_PATH)
		.then().statusCode(HttpStatus.SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_LOCATION_INTEGRITY_DATA_200_SCHEMA_JSON));
	}

	@Test
	public void shouldGetInternalServerErrorByLocationIntegrityDataListForMissingQueryParam() {
		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
		.when()
				.post(path + DATA_INTEGRITY_PATH)
		.then()
				.statusCode(SC_INTERNAL_SERVER_ERROR);

	}

	@Test
	public void shouldPostLocationIntegrityDataListForDateRange() {
		File file = new File(Thread.currentThread().getContextClassLoader().getResource("test-data.csv").getFile());
		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.multiPart(file)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
		.when()
				.post(path + DATA_INTEGRITY_PATH)
		.then().statusCode(HttpStatus.SC_OK)
				.body("status", equalTo("Completed"));
	}

	@Test
	public void shouldThrowErrorIfFileIsMissingPostLocationIntegrityDataListForDateRange() {
		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
		.when()
				.post(path + DATA_INTEGRITY_PATH)
		.then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR);
	}

}