package com.marksandspencer.location;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.github.fge.jackson.JsonLoader;
import com.marksandspencer.location.domain.RegisteredService;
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
import static org.hamcrest.core.IsEqual.equalTo;
import static org.hamcrest.core.StringEndsWith.endsWith;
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

	private String registryServiceUri = "/api/location/v1/";

	@MockBean
	private LocationService mockLocationService;

	private final String mockName = "Registry Service Test";

	private final String mockedRegistryNameForPut = "mockedregistryforput";

	private final String mockedRegistryNameForPost = "58a464f008525e208894e265";

	private final String mockedRegistryNameForDelete = "mockedRegistryNameDelete";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	@Test
	public void returns200() {
		final String path = baseUrl + port + registryServiceUri + "test";
		when(mockLocationService.getLocationById("test")).thenReturn(makeMockService());

		given().config(relaxedValidationConfig).get(path).then().statusCode(200).body("name", equalTo(mockName));
	}

	@Test
	public void putNewRegistrySuccess() {
		final String path = baseUrl + port + registryServiceUri;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		objectNode.set("name", new TextNode(mockedRegistryNameForPut));
		when(mockLocationService.addLocation(any())).thenReturn(new RegisteredService());
		when(mockLocationService.existsByLocationId(any())).thenReturn(false);

		given().config(relaxedValidationConfig)
				.body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().assertThat().header("Location", endsWith(("/api/location/v1/") + mockedRegistryNameForPut)).statusCode(HttpStatus.SC_CREATED);

		verify(mockLocationService, times(1)).addLocation(any());
	}

	@Test
	public void putNewRegistryWithNullName() {
		final String path = baseUrl + port + registryServiceUri;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		objectNode.putNull("name");
		when(mockLocationService.addLocation(any())).thenReturn(new RegisteredService());
		when(mockLocationService.existsByLocationId(any())).thenReturn(false);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).addLocation(any());
	}

	@Test
	public void putNewRegistryWithNullConsumers() {
		final String path = baseUrl + port + registryServiceUri;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		objectNode.putNull("consumers");
		when(mockLocationService.addLocation(any())).thenReturn(new RegisteredService());
		when(mockLocationService.existsByLocationId(any())).thenReturn(false);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).addLocation(any());
	}

	@Test
	public void putNewRegistryWithInvalidStatus() {
		final String path = baseUrl + port + registryServiceUri;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		objectNode.set("state", new TextNode("Others"));
		when(mockLocationService.addLocation(any())).thenReturn(new RegisteredService());
		when(mockLocationService.existsByLocationId(any())).thenReturn(false);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).addLocation(any());
	}

	@Test
	public void putNewRegistryDuplicateResource() {
		final String path = baseUrl + port + registryServiceUri;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(PUT_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		when(mockLocationService.addLocation(any())).thenReturn(new RegisteredService());
		when(mockLocationService.existsByLocationId(any())).thenReturn(true);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when().put(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).addLocation(any());
	}

	@Test
	public void postRegistrySuccess() {
		final String path =  baseUrl + port + registryServiceUri + mockedRegistryNameForPost;
		final RegisteredService mockedRegisteredService = mockForPostRegistrySuccess();
		final String mockRegistryId = "mockedforpostregistrysuccess";
		mockedRegisteredService.setId(mockRegistryId);
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(POST_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		objectNode.set("name", new TextNode(mockedRegistryNameForPost));
		when(mockLocationService.existsByLocationId(any())).thenReturn(true);
		when(mockLocationService.getLocationById(mockedRegistryNameForPost)).thenReturn(mockedRegisteredService);
		when(mockLocationService.updateLocation(any())).thenReturn(mockedRegisteredService);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON)
				.when().post(path)
				.then()//.assertThat().body(matchesJsonSchemaInClasspath(POST_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON))
				.statusCode(HttpStatus.SC_NO_CONTENT);
	}

	@Test
	public void postRegistryWhenResourceDoesNotExist() {
		final String path =  baseUrl + port + registryServiceUri + mockedRegistryNameForPost;
		final ObjectNode objectNode = (ObjectNode) getJsonObjectFromFile(POST_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON);
		when(mockLocationService.existsByLocationId(any())).thenReturn(false);

		given().config(relaxedValidationConfig).body(objectNode).contentType(ContentType.JSON).when()
				.post(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).updateLocation(any());
	}

	@Test
	public void deleteRegistrySuccess() {
		final String path =  baseUrl + port + registryServiceUri  + mockedRegistryNameForDelete;
		when(mockLocationService.existsByLocationId(mockedRegistryNameForDelete)).thenReturn(true);
		doNothing().when(mockLocationService).deleteByLocationId(mockedRegistryNameForDelete);

		given().config(relaxedValidationConfig).contentType(ContentType.JSON).when().delete(path)
				.then().statusCode(HttpStatus.SC_NO_CONTENT);
		verify(mockLocationService, times(1)).deleteByLocationId(mockedRegistryNameForDelete);
	}

	@Test
	public void deleteRegistryWhenResourceDoesNotExist() {
		final String path =  baseUrl + port + registryServiceUri + mockedRegistryNameForDelete;

		when(mockLocationService.existsByLocationId(mockedRegistryNameForDelete)).thenReturn(false);

		given().config(relaxedValidationConfig).contentType(ContentType.JSON).when().delete(path)
				.then().statusCode(HttpStatus.SC_BAD_REQUEST);
		verify(mockLocationService, never()).deleteByLocationId(mockedRegistryNameForDelete);
	}

	private RegisteredService makeMockService() {
		final RegisteredService mockService = new RegisteredService();
		mockService.setName(mockName);
		return mockService;
	}

	private RegisteredService mockForPostRegistrySuccess() {
		RegisteredService registeredService = null;
		final ObjectMapper mapper = new ObjectMapper();
		try {
			registeredService = mapper.readValue(this.getClass().getResource("/" + PUT_LOCATIONS_LOCATIONID_200_EXAMPLE_JSON), RegisteredService.class);
		} catch (IOException e) {
			e.printStackTrace();
		}

		return registeredService;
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
