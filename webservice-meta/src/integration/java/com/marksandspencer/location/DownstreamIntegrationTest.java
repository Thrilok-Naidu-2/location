package com.marksandspencer.location;

import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.configuration.UserConfig;
import com.marksandspencer.location.domain.DataIntegrityResult;
import com.marksandspencer.location.factory.LocationMetaFactory;
import com.marksandspencer.location.repository.LocationIntegrityDataRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.apache.http.HttpStatus;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("dev")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DownstreamIntegrationTest {

	static {
		System.setProperty("spring.data.mongodb.collectionName", "location-data-integrity-admin-test");
	}
	private static final String V1 = "v1/";

	private static final String DATA_INTEGRITY_PATH = "/data/integrity/";

	private final String startTime = "09.07.2018 06:16:37";

	private final String endTime = "09.07.2018 06:20:56";

	private static final String APPLICATION_NAME_HEADER = "Application-Name";

	private static final String TEST_HEADER = "Test";

	@Autowired
	private LocationIntegrityDataRepository locationIntegrityDataRepository;

	@Autowired
	private MongoTemplate mongoTemplate;

	@Autowired
	private LocationConfig locationConfig;

	@Autowired
	private UserConfig userConfig;

	@LocalServerPort
	private int port;

	private String path;

	private int initialData;

	private List<DataIntegrityResult> locationIntegrityData;

	private DataIntegrityResult testLocationIntegrityData = buildTestIntegrityData();

	private DataIntegrityResult buildTestIntegrityData() {
		return LocationMetaFactory.getLocationIntegrityData();
	}

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";
	
	private static final String LOCATION_INTEGRITY_DATA_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-location-integrity-data-200.schema.json";

	public static final String QUERY_PARAM_START_TIME = "startTime";

	public static final String QUERY_PARAM_END_TIME = "endTime";

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@BeforeEach
	public void setup() {
		path = locationConfig.getEndpoint() + ":" + port + "/api/meta/v1";
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());

		locationIntegrityData = new ArrayList<>();
		locationIntegrityData.add(testLocationIntegrityData);
		locationIntegrityDataRepository.saveAll(locationIntegrityData);
	}

	@BeforeAll
	public static void initialzeEnvironment() {

	}

	@AfterAll
	public void tearDown() {
		if (locationIntegrityData != null && locationIntegrityData.size() > 0) {
			locationIntegrityDataRepository.deleteAll(locationIntegrityData);
		}

		mongoTemplate.getCollection(System.getProperty("spring.data.mongodb.collectionName")).drop();
	}


	@Test
	public void shouldGetLocationIntegrityDataListForDateRange() {
		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_START_TIME, startTime)
				.queryParam(QUERY_PARAM_END_TIME, endTime)
		.when()
				.get(path + DATA_INTEGRITY_PATH)
		.then().statusCode(HttpStatus.SC_OK)
				.body(matchesJsonSchemaInClasspath(LOCATION_INTEGRITY_DATA_200_SCHEMA_JSON));
	}


}