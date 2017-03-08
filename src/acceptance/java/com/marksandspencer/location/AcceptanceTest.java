package com.marksandspencer.location;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.JsonLoader;
import com.marksandspencer.location.domain.Location;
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
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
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

	private static final String PUT_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON = "put-locations-locationId-200.example.json";

	private static final String POST_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON = "post-locations-locationId-200.example.json";

	@LocalServerPort
	private int port = 8443;

	private String baseUrl = "https://localhost:";

	private String registryServiceUri = "/api/locations/v1/";

	@MockBean
	private LocationService mockLocationService;

	private final String mockLocationId = "1234";

	private final String mockedLocationIdForPut = "11111";

	private final String mockedLocationIdForPost = "222222";

	private final String mockedLocationIdForDelete = "333333";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	@Test
	public void returns200() {
		final String path = baseUrl + port + registryServiceUri + mockLocationId;
		when(mockLocationService.getLocationById(mockLocationId)).thenReturn(makeMockLocation());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("locationId", equalTo(mockLocationId));
	}

	@Test
	public void putNewLocationSuccess() {
		final String path = baseUrl + port + registryServiceUri + mockedLocationIdForPut;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		objectNode.set("locationId", new TextNode(mockedLocationIdForPut));
		when(mockLocationService.addLocation(any())).thenReturn(new Location());
		when(mockLocationService.existsByLocationId(any())).thenReturn(false);

		given().config(relaxedValidationConfig)
				.body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().statusCode(HttpStatus.SC_CREATED).body("message", containsString("Success"));

		verify(mockLocationService, times(1)).addLocation(any());
	}

	@Test
	public void putNewLocationWithNullLocationId() {
		final String path = baseUrl + port + registryServiceUri + mockedLocationIdForPut;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		objectNode.putNull("locationId");
		when(mockLocationService.addLocation(any())).thenReturn(new Location());
		when(mockLocationService.existsByLocationId(any())).thenReturn(false);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).addLocation(any());
	}

	@Test
	public void putNewLocationDuplicateResource() {
		final String path = baseUrl + port + registryServiceUri + mockedLocationIdForPut;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		when(mockLocationService.addLocation(any())).thenReturn(new Location());
		when(mockLocationService.existsByLocationId(any())).thenReturn(true);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).addLocation(any());
	}

	@Test
	public void postLocationSuccess() {
		final String path =  baseUrl + port + registryServiceUri + mockedLocationIdForPost;
		final Location mockedLocation = mockForPostLocationSuccess();
		mockedLocation.setLocationId(mockedLocationIdForPost);
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(POST_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		objectNode.set("locationId", new TextNode(mockedLocationIdForPost));
		when(mockLocationService.existsByLocationId(any())).thenReturn(true);
		when(mockLocationService.getLocationById(mockedLocationIdForPost)).thenReturn(mockedLocation);
		when(mockLocationService.updateLocation(any())).thenReturn(mockedLocation);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON)
				.when().post(path)
				.then().statusCode(HttpStatus.SC_OK).body("message", containsString("Success"));
	}

	@Test
	public void postLocationWhenResourceDoesNotExist() {
		final String path =  baseUrl + port + registryServiceUri + mockedLocationIdForPost;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(POST_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		when(mockLocationService.existsByLocationId(any())).thenReturn(false);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when()
				.post(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).updateLocation(any());
	}

	@Test
	public void deleteLocationSuccess() {
		final String path =  baseUrl + port + registryServiceUri  + mockedLocationIdForDelete;
		when(mockLocationService.existsByLocationId(mockedLocationIdForDelete)).thenReturn(true);
		doNothing().when(mockLocationService).deleteByLocationId(mockedLocationIdForDelete);

		given().config(relaxedValidationConfig).contentType(ContentType.JSON).when().delete(path)
				.then().statusCode(HttpStatus.SC_OK).body("message", containsString("success"));
		verify(mockLocationService, times(1)).deleteByLocationId(mockedLocationIdForDelete);
	}

	@Test
	public void deleteLocationWhenResourceDoesNotExist() {
		final String path =  baseUrl + port + registryServiceUri + mockedLocationIdForDelete;

		when(mockLocationService.existsByLocationId(mockedLocationIdForDelete)).thenReturn(false);

		given().config(relaxedValidationConfig).contentType(ContentType.JSON).when().delete(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).deleteByLocationId(mockedLocationIdForDelete);
	}

	private Location makeMockLocation() {
		final Location mockLocation = new Location();
		mockLocation.setLocationId(mockLocationId);
		return mockLocation;
	}

	private Location mockForPostLocationSuccess() {
		Location location = null;
		final ObjectMapper mapper = new ObjectMapper();
		try {
			location = mapper.readValue(this.getClass().getResource("/" + POST_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON), Location.class);
		} catch (IOException e) {
			e.printStackTrace();
		}

		return location;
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
