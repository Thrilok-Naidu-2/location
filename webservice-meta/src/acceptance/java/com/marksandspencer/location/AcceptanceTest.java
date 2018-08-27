package com.marksandspencer.location;

import com.marksandspencer.location.configuration.UserConfig;
import com.marksandspencer.location.factory.LocationMetaFactory;
import com.marksandspencer.location.service.LocationMetaService;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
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

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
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


	private final String getLocationsDataIntegrityPath = "data/integrity";

	private final String getReconciliationData = "data/integrity/reconciliationDataSap";

    private final String reconciliationDataMongo = "data/integrity/reconciliationDataMongo";

	private final String startTime = "09.07.2018 06:16:37";

	private final String endTime = "09.07.2018 06:20:56";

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
	public void shouldReturnLocationIntegrityDataForDateRange() {
		final String path = baseUrl + port + locationMetaServiceUri + getLocationsDataIntegrityPath;
		when(locationMetaService.getLocationIntegrityDataForDateRange(startTime, endTime)).thenReturn(LocationMetaFactory.getLocationIntegrityData());

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_START_TIME, startTime)
				.queryParam(QUERY_PARAM_END_TIME, endTime)
				.get(path)
				.then()
				.statusCode(HttpStatus.SC_OK);
		verify(locationMetaService, times(1)).getLocationIntegrityDataForDateRange(startTime, endTime);
	}

    @Test
    public void shouldReturnReconciliationDataSapForDateRange() {
        final String path = baseUrl + port + locationMetaServiceUri + getReconciliationData;
        when(locationMetaService.getAdditionalDataInSap(startTime, endTime)).thenReturn(LocationMetaFactory.getAdditionalDataInSap());

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .config(relaxedValidationConfig)
                .queryParam(QUERY_PARAM_START_TIME, startTime)
                .queryParam(QUERY_PARAM_END_TIME, endTime)
                .get(path)
                .then()
                .statusCode(HttpStatus.SC_OK);
        verify(locationMetaService, times(1)).getAdditionalDataInSap(startTime, endTime);
    }

	@Test
	public void shouldReturnReconciliationDataMongoForDateRange() {
		final String path = baseUrl + port + locationMetaServiceUri + reconciliationDataMongo;
		when(locationMetaService.getAdditionalDataInMongo(startTime, endTime)).thenReturn(LocationMetaFactory.getAdditionalDataInMongo());

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.config(relaxedValidationConfig)
				.queryParam(QUERY_PARAM_START_TIME, startTime)
				.queryParam(QUERY_PARAM_END_TIME, endTime)
				.get(path)
				.then()
				.statusCode(HttpStatus.SC_OK);
		verify(locationMetaService, times(1)).getAdditionalDataInMongo(startTime, endTime);
	}
}
