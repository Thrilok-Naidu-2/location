package com.marksandspencer.location.times;

import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.configuration.SecurityConfig;
import com.marksandspencer.location.factory.LocationTimesFactory;
import com.marksandspencer.location.service.LocationTimesService;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.apache.http.HttpStatus;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.skyscreamer.jsonassert.JSONAssert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("test")
public class LocationTimesAcceptanceTest {

	@LocalServerPort
	private int port;

	@Autowired
	private LocationConfig locationConfig;

	private String locationTimesServiceUri = "/api/locations/v1/times/";

	@MockBean(name = "locationTimesService")
	private LocationTimesService mockLocationTimesService;

	private final String mockLocationId = "5012068013798";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


	@Autowired
	private SecurityConfig securityConfig;


	@BeforeClass
	public static void beforeClass() {
		Hystrix.reset();
	}

	@Before
	public void setup() {
		final SecurityConfig.User user = securityConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
	}

	@Test
	public void shouldGetLocationTimes() {
		final String path = locationConfig.getEndpoint() + ":" + port + locationTimesServiceUri + mockLocationId;;

		when(mockLocationTimesService.getLocationTimesById(mockLocationId)).thenReturn(LocationTimesFactory.getLocationTimes());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("locationId", equalTo(mockLocationId));
		verify(mockLocationTimesService, times(1)).getLocationTimesById(anyString());
	}

//	@Test
//	public void shouldGetLocationIdForMissingTimeInformation() {
//		when(mockLocationTimesService.getLocationTimesById(mockLocationId)).thenReturn(LocationTimesFactory.getLocationTimesWithoutTimeInfo());
//
//		RestAssuredMockMvc.given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
//				.when().get(LOCATION_PATH +  mockLocationId).then().statusCode(HttpStatus.SC_OK).assertThat()
//				.body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-times-200.schema.json"));
//	}

	/**
	 * This test is additional to #assertContent(). Its aim is to validate the fields and values sent back to the client
	 * because it can happen different ways even if all cases valid according to the schema.
	 * This test also validates the content but less flexible and more difficult to maintain than #assertContent(). Therefore #assertContent() is considered as the primary
	 * test for content. This test is considered a "nice to have" test and should be maintained as long as reasonable.
	 */
	private void assertFormat(ValidatableResponse blobContent, String expectedFormat) {

		String bodyJson = blobContent.extract().body().asString();

		String expectedJson = "";
				//readFile(expectedFormat);

		//Only makes sense with strict. The order should not matter, why strict can be too strict, but the presence of fields does matter, therefore strict is needed.
		assertEquals(expectedJson, bodyJson, true);
	}

}
