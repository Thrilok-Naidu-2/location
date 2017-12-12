package com.marksandspencer.location.times;

import com.marksandspencer.location.configuration.SecurityConfig;
import com.marksandspencer.location.factory.LocationTimesFactory;
import com.marksandspencer.location.service.LocationTimesService;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.anyString;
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
public class LocationTimesAcceptanceTest {

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String locationTimesServiceUri = "/api/locations/v1/times/";

	private final String getLocationByLocationsId = "details";

	private final String searchUrl = "search";

	private final String mockLocationName = "Marble";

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

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		final SecurityConfig.User user = securityConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
	}

	@Test
	public void shouldGetLocationTimes() {
		final String path = baseUrl + port + locationTimesServiceUri + mockLocationId;
		when(mockLocationTimesService.getLocationTimesById(mockLocationId)).thenReturn(LocationTimesFactory.getLocationTimes());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("locationId", equalTo(mockLocationId));
		verify(mockLocationTimesService, times(1)).getLocationTimesById(anyString());
	}

}
