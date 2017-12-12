package com.marksandspencer.location;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.fge.jackson.JsonLoader;
import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.configuration.SecurityConfig;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.location.times.LocationTimes;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.factory.LocationTimesFactory;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.repository.LocationTimesRepository;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.junit.After;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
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
@ActiveProfiles(profiles = "dev")
public class DownstreamIntegrationTest {

	private static final String V1 = "v1/";

	private static final String DEFAULT_LOCATION_ID = LocationFactory.DEFAULT_LOCATION_ID;

	private static final String DEFAULT_LOCATION_TIMES_ID = LocationTimesFactory.DEFAULT_LOCATION_ID;

	@Autowired
	private LocationTimesRepository locationTimesRepository;

	@Autowired
	private LocationRepository locationRepository;

	@Autowired
	private LocationConfig locationConfig;

	@Autowired
	private SecurityConfig securityConfig;

	@LocalServerPort
	private int port;

	private String path;

	private final String getLocationPathId = "id/";

	private final String getLocationPathName = "name/";

	private final String getLocationTimesPath = "times/";

	private int initialData;

	private List<Location> newlyCreatedLocations;

	private Location testService = buildTestService();

	private List<LocationTimes> newlyCreatedLocationTimes;

	private LocationTimes testLocationTimesService = buildLocationTimesTestService();

	private String mockLocationId = "0000000000001";

	private String mockLocationName = "Do";

	private Location buildTestService() {
		return LocationFactory.getLocation();
	}

	private LocationTimes buildLocationTimesTestService() {
		return LocationTimesFactory.getLocationTimes();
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

		newlyCreatedLocationTimes = new ArrayList<LocationTimes>();

		locationTimesRepository.save(testLocationTimesService);
		newlyCreatedLocationTimes.add(testLocationTimesService);
	}

	@After
	public void tearDown() {
		if (newlyCreatedLocations != null && newlyCreatedLocations.size() > 0) {
			locationRepository.delete(newlyCreatedLocations);
		}

		if (newlyCreatedLocationTimes != null && newlyCreatedLocationTimes.size() > 0) {
			locationTimesRepository.delete(newlyCreatedLocationTimes);
		}
	}

	@Ignore
	@Test
	public void getsLocations() {
		given()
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
	public void getsLocationByName() {
		given()
				.config(relaxedValidationConfig)
				.when()
				.get(path + V1 + getLocationPathName + testService.getLocationName())
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-200.schema.json"));
	}

	@Test
	public void searchLocations() {
		given()
				.config(relaxedValidationConfig)
		.when()
				.get(path + V1 + "search?locationId=" + mockLocationId + "&locationName=" + mockLocationName)
		.then()
				.statusCode(200);
	}

	@Test
	public void getLocationTimesById() {
		given()
				.config(relaxedValidationConfig)
				.when()
				.get(path + V1 + getLocationTimesPath + testLocationTimesService.getLocationId())
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-times-200.schema.json"));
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