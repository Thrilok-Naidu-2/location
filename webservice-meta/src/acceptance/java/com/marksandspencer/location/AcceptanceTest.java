package com.marksandspencer.location;

import com.marksandspencer.location.configuration.UserConfig;
import com.marksandspencer.location.domain.response.LocationCountResponse;
import com.marksandspencer.location.factory.LocationMetaFactory;
import com.marksandspencer.location.service.LocationMetaService;
import com.mongodb.MongoException;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.core.IsEqual.equalTo;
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
@ActiveProfiles("test")
public class AcceptanceTest {

	public static final String QUERY_PARAM_FROM_DATE = "fromDate";

	public static final String QUERY_PARAM_TO_DATE = "toDate";

	private static final String APPLICATION_NAME_HEADER = "Application-Name";

	private static final String TEST_HEADER = "Test";

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String locationMetaServiceUri = "/api/meta/v1/";

	@MockBean(name = "locationMetaService")
	private LocationMetaService locationMetaService;


	private final String getLocationsCountPath = "count/";

	private final String getLocationsDataIntegrityPath = "data/integrity";

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";

	private static final String hiddenErrorMessage = "test error message that should not be output in response body";

	private final String message = "message";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	@Autowired
	private UserConfig userConfig;

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
	}

	@Test
	public void shouldGetLocationCount() {
		final String path = baseUrl + port + locationMetaServiceUri + getLocationsCountPath;
		when(locationMetaService.getLocationsCount()).thenReturn(new LocationCountResponse(100L));

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.contentType(ContentType.JSON)
				.get(path)
				.then()
				.statusCode(HttpStatus.SC_OK)
				.body("count", equalTo(100));

		verify(locationMetaService, times(1)).getLocationsCount();
	}

	@Test
	public void shouldThrowInternalServerErrorForDbDownException() {
		final String path = baseUrl + port + locationMetaServiceUri + getLocationsDataIntegrityPath;
		when(locationMetaService.getLocationIntegrityDataForDateRange(fromDateStr, toDateStr)).thenThrow(new MongoException(hiddenErrorMessage));

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROM_DATE, fromDateStr)
				.queryParam(QUERY_PARAM_TO_DATE, toDateStr)
				.get(path)
				.then()
				.statusCode(org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR)
				.body(message, not(containsString(hiddenErrorMessage)));

		verify(locationMetaService, times(1)).getLocationIntegrityDataForDateRange(fromDateStr, toDateStr);
	}

	@Test
	public void shouldThrowInternalServerErrorForErrorHandledByResponseEntityExceptionHandler() {
		final String path = baseUrl + port + locationMetaServiceUri + getLocationsDataIntegrityPath;
		when(locationMetaService.getLocationIntegrityDataForDateRange(fromDateStr, toDateStr)).thenThrow(new AsyncRequestTimeoutException());

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROM_DATE, fromDateStr)
				.queryParam(QUERY_PARAM_TO_DATE, toDateStr)
				.get(path)
				.then()
				.statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE)
				.body(message, not(containsString(hiddenErrorMessage)))
				.and().body(message, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));

		verify(locationMetaService, times(1)).getLocationIntegrityDataForDateRange(fromDateStr, toDateStr);
	}

	@Test
	public void shouldReturnLocationIntegrityDataForDateRange() {
		final String path = baseUrl + port + locationMetaServiceUri + getLocationsDataIntegrityPath;
		when(locationMetaService.getLocationIntegrityDataForDateRange(fromDateStr, toDateStr)).thenReturn(LocationMetaFactory.getLocationIntegrityData());

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_FROM_DATE, fromDateStr)
				.queryParam(QUERY_PARAM_TO_DATE, toDateStr)
				.get(path)
				.then()
				.statusCode(HttpStatus.SC_OK)
				.body("status", equalTo("Completed"));

		verify(locationMetaService, times(1)).getLocationIntegrityDataForDateRange(fromDateStr, toDateStr);
	}
}
