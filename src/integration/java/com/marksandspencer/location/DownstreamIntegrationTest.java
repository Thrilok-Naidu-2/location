package com.marksandspencer.location;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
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
import static org.junit.Assert.assertEquals;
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

	private List<Location> initialData;

	private List<Location> newlyCreatedLocations;

	private Location testService = buildTestService();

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

		initialData = locationRepository.findAll();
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
				.body("locations.listing.size()", equalTo(initialData.size() + 1));
	}

	@Test
	public void getsLocationByName() {
		given().config(relaxedValidationConfig).get(path + V1 + testService.getLocationId())
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/get-locations-locationId.schema.json"));
	}

	@Test
	public void putLocationSuccess() {
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile("put-locations-locationId-200.example.json");
		final String mockedLocationId = "1546234";
		objectNode.set("locationId", new TextNode(mockedLocationId));

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON)
				.when().put(path + V1 + mockedLocationId)
				.then().assertThat().statusCode(HttpStatus.SC_CREATED);

		final Location createdLocation = locationRepository.findByLocationId(mockedLocationId);
		if (createdLocation != null) {
			newlyCreatedLocations.add(createdLocation);
		}

		given().config(relaxedValidationConfig).get(path  + V1 + mockedLocationId)
				.then().statusCode(200).body(matchesJsonSchemaInClasspath("contract/raml/get-locations-locationId.schema.json"));
	}

	@Test
	public void putLocationForExistingResourceReturningError() {
		given().config(relaxedValidationConfig).body(testService).contentType(ContentType.JSON)
				.when().put(path + V1 + testService.getLocationId())
				.then().assertThat().statusCode(HttpStatus.SC_BAD_REQUEST);
	}

	@Test
	public void postLocationSuccess() {
		final String mockedPostcode = "MOCKED";
		testService.setPostcode("MOCKED");
		given().config(relaxedValidationConfig).body(testService).contentType(ContentType.JSON)
				.when().post(path + V1 + testService.getLocationId())
				.then().assertThat().statusCode(HttpStatus.SC_OK);

		final String postcodeFromDb = locationRepository.findByLocationId(testService.getLocationId()).getPostcode();
		assertEquals("The new value given in the post body is not updated in the database", mockedPostcode, postcodeFromDb);
	}

	@Test
	public void deleteLocationSuccess() {
		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.when().delete(path + V1 + testService.getLocationId())
				.then().assertThat().statusCode(HttpStatus.SC_OK);

		newlyCreatedLocations.remove(testService);
	}

	@Test
	public void deleteLocationResourceDoesNotExists() {
		final String nonExistingResourceId = "9966775533";
		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.when().delete(path + V1 + nonExistingResourceId)
				.then().assertThat().statusCode(HttpStatus.SC_BAD_REQUEST);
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