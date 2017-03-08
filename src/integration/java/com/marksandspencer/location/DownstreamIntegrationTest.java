package com.marksandspencer.location;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.JsonLoader;
import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.configuration.SecurityConfig;
import com.marksandspencer.location.domain.RegisteredService;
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

	private List<RegisteredService> initialData;

	private List<RegisteredService> newlyCreatedRegisteredServices;

	private RegisteredService testService = buildTestService();

	private RegisteredService buildTestService() {
		return LocationFactory.getLocation();
	}

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		path = locationConfig.getEndpoint() + ":" + port + "/api/location/";
		final SecurityConfig.User user = securityConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
		newlyCreatedRegisteredServices = new ArrayList<RegisteredService>();

		initialData = locationRepository.findAll();
		locationRepository.save(testService);
		newlyCreatedRegisteredServices.add(testService);
	}

	@After
	public void tearDown() {
		if (newlyCreatedRegisteredServices != null && newlyCreatedRegisteredServices.size() > 0) {
			locationRepository.delete(newlyCreatedRegisteredServices);
		}
	}

	@Test
	public void getsRegisteredServices() {
		given().config(relaxedValidationConfig).get(path + V1 + "listing")
				.then()
				.statusCode(200)
				.body("location.listing.size()", equalTo(initialData.size() + 1));
	}

	@Test
	public void getsRegisteredServiceByName() {
		given().config(relaxedValidationConfig).get(path + V1 + testService.getName())
				.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath("contract/raml/get-locations-locationId.schema.json"));
	}

	@Test
	public void putRegisteredServiceSuccess() {
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile("put-locations-locationId-200.example.json");
		final String mockedServiceName = "abcdaddta";
		objectNode.set("name", new TextNode(mockedServiceName));

		final String resourceLocation = given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON)
				                              .when().put(path + "v1")
				                              .then().assertThat().statusCode(HttpStatus.SC_CREATED)
				                              .extract().header("Location");


		final RegisteredService createdRegisteredService = locationRepository.findByLocationId(mockedServiceName);
		if (createdRegisteredService != null) {
			newlyCreatedRegisteredServices.add(createdRegisteredService);
		}

		given().config(relaxedValidationConfig).get(path  + V1 + mockedServiceName)
				.then().statusCode(200).body(matchesJsonSchemaInClasspath("contract/raml/get-locations-locationId.schema.json"));
	}

	@Test
	public void putRegisteredServiceInvalidProvidersReturningError() {
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile("put-locations-locationId-200.example.json");
		objectNode.putNull("providers");

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON)
				.when().put(path + V1)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
	}

	@Test
	public void putRegisteredServiceForExistingResourceReturningError() {
		given().config(relaxedValidationConfig).body(testService).contentType(ContentType.JSON)
				.when().put(path + V1)
				.then().assertThat().statusCode(HttpStatus.SC_BAD_REQUEST);
	}

	@Test
	public void postRegisteredServiceSuccess() {
		final String mockedDescription = "MOCKED";
		testService.setDescription("MOCKED");
		given().config(relaxedValidationConfig).body(testService).contentType(ContentType.JSON)
				.when().post(path + V1 + testService.getName())
				.then().assertThat().statusCode(HttpStatus.SC_NO_CONTENT);

		final String descriptionFromDb = locationRepository.findByLocationId(testService.getName()).getDescription();
		assertEquals("The new value given in the post body is not updated in the database", mockedDescription, descriptionFromDb);
	}

	@Test
	public void postRegisteredServiceInvalidRequestReturningError() {
		testService.setConsumers(null);
		given().config(relaxedValidationConfig).body(testService).contentType(ContentType.JSON)
				.when().post(path + V1 + testService.getName())
				.then().assertThat().statusCode(HttpStatus.SC_BAD_REQUEST);
	}

	@Test
	public void deleteRegisteredServiceSuccess() {
		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.when().delete(path + V1 + testService.getName())
				.then().assertThat().statusCode(HttpStatus.SC_NO_CONTENT);

		newlyCreatedRegisteredServices.remove(testService);
	}

	@Test
	public void deleteRegisteredServiceResourceDoesNotExists() {
		final String nonExistingResourceName = "dummy12dataxxx12";
		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.when().delete(path + V1 + nonExistingResourceName)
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