package com.marksandspencer.location;

import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.location.configuration.UserConfig;
import com.marksandspencer.location.factory.LocationMetaFactory;
import com.marksandspencer.location.service.LocationMetaService;
import com.mongodb.MongoException;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Arrays;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR;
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
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false", "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class AcceptanceTest {

	public static final String QUERY_PARAM_START_TIME = "startTime";

	public static final String QUERY_PARAM_END_TIME = "endTime";

	private static final String APPLICATION_NAME_HEADER = "Application-Name";

	private static final String TEST_HEADER = "Test";

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String locationMetaServiceUri = "/api/meta/v1/";

	@MockBean(name = "locationMetaService")
	private LocationMetaService locationMetaService;


	private final String locationsDataIntegrityPath = "data/integrity";

	private final String reconciliationDataSapPath = "data/integrity/reconciliationDataSap";

    private final String reconciliationDataMongoPath = "data/integrity/reconciliationDataMongo";

	private final String startTime = "09.07.2018 06:16:37";

	private final String endTime = "09.07.2018 06:20:56";

    private static final String hiddenErrorMessage = "test error message that should not be output in response body";

    private final String message = "message";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	@Autowired
	private UserConfig userConfig;

	@RegisterExtension
	public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

	@BeforeAll
	public static void setUpEnvVars() throws Exception {
		System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
	}

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@BeforeEach
	public void setup() {
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
	}

	@Test
	public void shouldReturnLocationIntegrityDataForDateRange() {
		final String path = baseUrl + port + locationMetaServiceUri + locationsDataIntegrityPath;
		when(locationMetaService.getLocationIntegrityDataForDateRange(startTime, endTime)).thenReturn(LocationMetaFactory.getLocationIntegrityData());

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_START_TIME, startTime)
				.queryParam(QUERY_PARAM_END_TIME, endTime)
				.get(path)
				.then()
				.statusCode(HttpStatus.SC_OK)
                .body("additionalLocationsInMongo", equalTo(Arrays.asList("5012068020109")))
                .body("additionalSapSiteCountInMongo", equalTo(Arrays.asList("6101")))
                .body("additionalLocationsInSap", equalTo(Arrays.asList("5012068007704")))
                .body("additionalSapSiteCountInSap", equalTo(Arrays.asList("0770")));
		verify(locationMetaService, times(1)).getLocationIntegrityDataForDateRange(startTime, endTime);
	}

    @Test
    public void shouldReturnReconciliationDataSapForDateRange() {
        final String path = baseUrl + port + locationMetaServiceUri + reconciliationDataSapPath;
        when(locationMetaService.getAdditionalDataInSap(startTime, endTime)).thenReturn(LocationMetaFactory.getAdditionalDataInSap());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .queryParam(QUERY_PARAM_START_TIME, startTime)
                .queryParam(QUERY_PARAM_END_TIME, endTime)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK)
                .body("additionalLocationsInSap", equalTo(Arrays.asList("5012068007704")))
                .body("additionalSapSiteCountInSap", equalTo(Arrays.asList("0770")));
        verify(locationMetaService, times(1)).getAdditionalDataInSap(startTime, endTime);
    }

	@Test
	public void shouldReturnReconciliationDataMongoForDateRange() {
		final String path = baseUrl + port + locationMetaServiceUri + reconciliationDataMongoPath;
		when(locationMetaService.getAdditionalDataInMongo(startTime, endTime)).thenReturn(LocationMetaFactory.getAdditionalDataInMongo());

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_START_TIME, startTime)
				.queryParam(QUERY_PARAM_END_TIME, endTime)
				.get(path)
				.then()
				.statusCode(HttpStatus.SC_OK)
                .body("additionalLocationsInMongo", equalTo(Arrays.asList("5012068020109")))
                .body("additionalSapSiteCountInMongo", equalTo(Arrays.asList("6101")));
		verify(locationMetaService, times(1)).getAdditionalDataInMongo(startTime, endTime);
	}

    @Test
    public void shouldThrowInternalServerErrorForDbDownException() {
        final String path = baseUrl + port + locationMetaServiceUri + locationsDataIntegrityPath;
        when(locationMetaService.getLocationIntegrityDataForDateRange(startTime, endTime)).thenThrow(new MongoException(hiddenErrorMessage));

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .queryParam(QUERY_PARAM_START_TIME, startTime)
                .queryParam(QUERY_PARAM_END_TIME, endTime)
                .get(path).then()
                .statusCode(SC_INTERNAL_SERVER_ERROR)
                .body(message, not( containsString(hiddenErrorMessage)));
        verify(locationMetaService, times(1)).getLocationIntegrityDataForDateRange(startTime, endTime);
    }
}
