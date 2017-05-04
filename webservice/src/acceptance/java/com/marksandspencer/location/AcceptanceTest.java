package com.marksandspencer.location;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.JsonLoader;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.exception.LocationAlreadyExistsException;
import com.marksandspencer.location.factory.LocationFactory;
import com.marksandspencer.location.service.LocationService;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.IOException;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
public class AcceptanceTest {

	private static final String POST_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON = "contract/raml/post-locations-locationId-200.example.json";

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String registryServiceUri = "/api/locations/v1/";

	@MockBean(name = "locationService")
	private LocationService mockLocationService;

	private final String mockLocationId = "178945";

	private final String mockedLocationIdForPost = "222222";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	@Test
	public void shouldGetLocation() {
		final String path = baseUrl + port + registryServiceUri + mockLocationId;
		when(mockLocationService.getLocationById(mockLocationId)).thenReturn(LocationFactory.getLocation());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("locationId", equalTo(mockLocationId));
		verify(mockLocationService, times(1)).getLocationById(any());
	}

	@Test
	public void postLocationSuccess() {
		final String path =  baseUrl + port + registryServiceUri + mockedLocationIdForPost;
		final Location mockedLocation = LocationFactory.getLocation();
		mockedLocation.setLocationId(mockedLocationIdForPost);
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(POST_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		objectNode.set("locationId", new TextNode(mockedLocationIdForPost));
		when(mockLocationService.existsByLocationId(any())).thenReturn(true);
		when(mockLocationService.getLocationById(mockedLocationIdForPost)).thenReturn(mockedLocation);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON)
				.when().post(path)
				.then().statusCode(HttpStatus.SC_OK).body("message", containsString("Success"));
	}

	@Test
	public void postLocationWhenResourceDoesNotExist() {
		final String path =  baseUrl + port + registryServiceUri + mockedLocationIdForPost;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(POST_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		when(mockLocationService.existsByLocationId(any())).thenReturn(false);
		doThrow(new LocationAlreadyExistsException("test message")).when(mockLocationService).updateLocation(any());

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when()
				.post(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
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
