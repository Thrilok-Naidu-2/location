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

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
public class DownstreamIntegrationTest {

	private static final String V1 = "v1/";


	private static final String DATA_INTEGRITY_PATH = "/data/integrity/";

	private final String startTime = "09.07.2018 06:16:37";

	private final String endTime = "09.07.2018 06:20:56";

	private static final String APPLICATION_NAME_HEADER = "Application-Name";

	private static final String TEST_HEADER = "Test";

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
	@Before
	public void setup() {
		path = locationConfig.getEndpoint() + ":" + port + "/api/meta/v1";
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());

		locationIntegrityData = new ArrayList<>();
		locationIntegrityData.add(testLocationIntegrityData);
		locationIntegrityDataRepository.save(locationIntegrityData);
	}

	@After
	public void tearDown() {
		if (locationIntegrityData != null && locationIntegrityData.size() > 0) {
			locationIntegrityDataRepository.delete(locationIntegrityData);
		}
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