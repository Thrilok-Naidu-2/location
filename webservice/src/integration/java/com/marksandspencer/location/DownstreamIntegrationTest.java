package com.marksandspencer.location;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.fge.jackson.JsonLoader;
import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.configuration.SecurityConfig;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.repository.LocationRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class DownstreamIntegrationTest {

	public static final String V1 = "v1/";

	@Autowired
	private LocationRepository locationRepository;

	@Autowired
	private LocationConfig locationConfig;

	@Autowired
	private SecurityConfig securityConfig;

	@LocalServerPort
	private int port;

	private String path;

	private int initialData;

	private List<Location> newlyCreatedLocations;

	private Location testService = buildTestService();

	private String mockLocationId = "1";

	private String mockLocationName = "Do";

	private Location buildTestService() {
		return LocationFactory.getLocation();
	}

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		path = locationConfig.getEndpoint() + ":" + port + "/api/locations/";
		final SecurityConfig.User user = securityConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
		newlyCreatedLocations = new ArrayList<Location>();

		initialData = (int) locationRepository.count();
		locationRepository.save(testService);
		newlyCreatedLocations.add(testService);
	}

	@After
	public void tearDown() {
		if (newlyCreatedLocations != null && newlyCreatedLocations.size() > 0) {
			locationRepository.delete(newlyCreatedLocations);
		}
	}

	@Test
	public void getsLocations() {
		given().config(relaxedValidationConfig).get(path + V1 + "listing")
				.then()
				.statusCode(200)
				.body("locations.listing.content.size()", equalTo(initialData + 1));
	}

	@Test
	public void getsLocationByName() {
		given().config(relaxedValidationConfig).get(path + V1 + testService.getLocationId())
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/get-locations-locationId.schema.json"));
	}

	@Test
	public void postLocationSuccess() {
		given().config(relaxedValidationConfig).body(testService).contentType(ContentType.JSON)
				.when().post(path + V1 + testService.getLocationId())
				.then().assertThat().statusCode(HttpStatus.SC_OK);

	}

	@Test
	public void getLocationsByLocationIds() {
		given().config(relaxedValidationConfig).contentType(ContentType.JSON).body("{\"locationId\":[\"7845\",\"2\"]" + "\n}")
				.post(path + V1 + "details")
				.then()
				.statusCode(200)
				.body("locations.listing.size()", equalTo(1));
	}

	@Test
	public void searchLocations() {
		given().config(relaxedValidationConfig).get(path + V1 + "search?locationId=" + mockLocationId + "&locationName=" + mockLocationName)
				.then()
				.statusCode(200);
	}

	private JsonNode getJsonObjectFromFile(final String fileName) {
		final JsonNode jsonNode;
		try {
			jsonNode = JsonLoader.fromResource("/" + fileName);
			return jsonNode;
		} catch (IOException e) {
			e.printStackTrace();
		}

		return null;
	}

}