package com.marksandspencer.location.group;

import com.marksandspencer.location.configuration.UserConfig;
import com.marksandspencer.location.service.LocationGroupService;
import com.marksandspencer.location.testdata.LocationGroupFactory;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("test")
@DirtiesContext
public class LocationGroupAcceptanceTest {

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String locationServiceUri = "/api/locations/v1/";

	private final String getLocationGroupById = "locationgroup/";

	@MockBean(name = "locationGroupService")
	private LocationGroupService locationGroupService;

	private final String mockLocationGroupId = "0000000001874";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	@Autowired
	private UserConfig userConfig;

	private static final String APPLICATION_NAME_HEADER = "Application-Name";

	private static final String TEST_HEADER = "Test";


	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
	}

	@Test
	public void shouldGetLocationGroups() {
		final String path = baseUrl + port + locationServiceUri + getLocationGroupById + mockLocationGroupId;
		when(locationGroupService.getLocationGroupById(mockLocationGroupId)).thenReturn(LocationGroupFactory.getLocationGroup());

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.contentType(ContentType.JSON)
				.get(path)
				.then()
				.statusCode(HttpStatus.SC_OK)
				.body("ID", equalTo(mockLocationGroupId));

		verify(locationGroupService, times(1)).getLocationGroupById(anyString());
	}


}
