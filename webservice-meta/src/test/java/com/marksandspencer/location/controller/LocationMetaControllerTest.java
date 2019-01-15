package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.DataIntegrityResult;
import com.marksandspencer.location.domain.projections.AdditionalDataMongo;
import com.marksandspencer.location.domain.projections.AdditionalDataSap;
import com.marksandspencer.location.exception.ValidationException;
import com.marksandspencer.location.factory.LocationMetaFactory;
import com.marksandspencer.location.handler.exception.RestResponseEntityExceptionHandler;
import com.marksandspencer.location.service.LocationMetaService;
import com.marksandspencer.location.service.impl.LocationMetaServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class LocationMetaControllerTest {

	private static final String META_SERVICE_PATH = "/api/meta/v1/";

	private static final String DATA_INTEGRITY_PATH = META_SERVICE_PATH + "data/integrity";

	private static final String RECONCILIATION_DATA_SAP = META_SERVICE_PATH + "data/integrity/reconciliationDataSap";

    private static final String RECONCILIATION_DATA_MONGO = META_SERVICE_PATH + "data/integrity/reconciliationDataMongo";

	private final String startTime = "09.07.2018 06:16:37";

	private final String endTime = "09.07.2018 06:20:56";

	private final String invalidDateTime = "09-07-2018";

	private final DataIntegrityResult defaultLocationIntegrityData = LocationMetaFactory.getLocationIntegrityData();

	private final AdditionalDataSap additionalDataInSap = LocationMetaFactory.getAdditionalDataInSap();

    private final AdditionalDataMongo additionalDataInMongo = LocationMetaFactory.getAdditionalDataInMongo();

	private final LocationMetaService locationMetaService = mock(LocationMetaServiceImpl.class);

	public static final String QUERY_PARAM_START_TIME = "startTime";

	public static final String QUERY_PARAM_END_TIME = "endTime";

	private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";

	private static final String LOCATION_INTEGRITY_DATA_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-location-integrity-data-200.schema.json";

    private static final String LOCATION_INTEGRITY_DATA_SAP_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-location-integrity-data-sap-200.schema.json";

    private static final String LOCATION_INTEGRITY_DATA_MONGO_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-location-integrity-data-mongo-200.schema.json";

    private static final String APPLICATION_NAME_HEADER = "Application-Name";

	private static final String TEST_HEADER = "Test";

	@BeforeEach
	public void setup() {
		final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new LocationMetaController(locationMetaService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
		RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
	}

	@Test
	public void shouldReturnSuccessForLocationIntegrityDataListForDateRange() throws Exception {
		when(locationMetaService.getLocationIntegrityDataForDateRange(startTime, endTime)).thenReturn(defaultLocationIntegrityData);

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.queryParam(QUERY_PARAM_START_TIME, startTime)
				.queryParam(QUERY_PARAM_END_TIME, endTime)
		.when()
				.get(DATA_INTEGRITY_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(LOCATION_INTEGRITY_DATA_200_SCHEMA_JSON));

		verify(locationMetaService, times(1)).getLocationIntegrityDataForDateRange(startTime, endTime);
	}

    @Test
    public void shouldReturnSuccessForReconciliationDataSapForDateRange() throws Exception {
        when(locationMetaService.getAdditionalDataInSap(startTime, endTime)).thenReturn(additionalDataInSap);

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .queryParam(QUERY_PARAM_START_TIME, startTime)
                .queryParam(QUERY_PARAM_END_TIME, endTime)
                .when()
                .get(RECONCILIATION_DATA_SAP)
                .then()
                .statusCode(SC_OK)
                .body(matchesJsonSchemaInClasspath(LOCATION_INTEGRITY_DATA_SAP_200_SCHEMA_JSON));

        verify(locationMetaService, times(1)).getAdditionalDataInSap(startTime, endTime);
    }

	@Test
	public void shouldReturnSuccessForReconciliationDataMongoForDateRange() throws Exception {
		when(locationMetaService.getAdditionalDataInMongo(startTime, endTime)).thenReturn(additionalDataInMongo);

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.queryParam(QUERY_PARAM_START_TIME, startTime)
				.queryParam(QUERY_PARAM_END_TIME, endTime)
				.when()
				.get(RECONCILIATION_DATA_MONGO)
				.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(LOCATION_INTEGRITY_DATA_MONGO_200_SCHEMA_JSON));

		verify(locationMetaService, times(1)).getAdditionalDataInMongo(startTime, endTime);
	}

	@Test
    public void shouldReturnBadRequestForLocationIntegrityDataListForDateRange() throws Exception {

        when(locationMetaService.getLocationIntegrityDataForDateRange(invalidDateTime, endTime)).thenThrow(new ValidationException(invalidDateTime + " Invalid date-time format, accepts in dd.mm.yyyy HH:mm:ss format"));

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .queryParam(QUERY_PARAM_START_TIME, invalidDateTime)
                .queryParam(QUERY_PARAM_END_TIME, endTime)
                .when()
                .get(DATA_INTEGRITY_PATH)
                .then()
                .statusCode(SC_BAD_REQUEST);

        verify(locationMetaService, times(1)).getLocationIntegrityDataForDateRange(invalidDateTime, endTime);
    }

    @Test
    public void shouldReturnBadRequestForReconciliationDataSapForDateRange() throws Exception {

        when(locationMetaService.getAdditionalDataInSap(startTime, invalidDateTime)).thenThrow(new ValidationException(invalidDateTime + " Invalid date-time format, accepts in dd.mm.yyyy HH:mm:ss format"));

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .queryParam(QUERY_PARAM_START_TIME, startTime)
                .queryParam(QUERY_PARAM_END_TIME, invalidDateTime)
                .when()
                .get(RECONCILIATION_DATA_SAP)
                .then()
                .statusCode(SC_BAD_REQUEST);

        verify(locationMetaService, times(1)).getAdditionalDataInSap(startTime, invalidDateTime);
    }

    @Test
    public void shouldReturnBadRequestForReconciliationDataMongoForDateRange() throws Exception {
        when(locationMetaService.getAdditionalDataInMongo(invalidDateTime, endTime)).thenThrow(new ValidationException(invalidDateTime + " Invalid date-time format, accepts in dd.mm.yyyy HH:mm:ss format"));

        given()
                .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                .queryParam(QUERY_PARAM_START_TIME, invalidDateTime)
                .queryParam(QUERY_PARAM_END_TIME, endTime)
                .when()
                .get(RECONCILIATION_DATA_MONGO)
                .then()
                .statusCode(SC_BAD_REQUEST);

        verify(locationMetaService, times(1)).getAdditionalDataInMongo(invalidDateTime, endTime);
    }
}
