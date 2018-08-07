package com.marksandspencer.location.controller;

import com.marksandspencer.location.domain.LocationIntegrityData;
import com.marksandspencer.location.domain.response.LocationCountResponse;
import com.marksandspencer.location.factory.LocationMetaFactory;
import com.marksandspencer.location.handler.exception.RestResponseEntityExceptionHandler;
import com.marksandspencer.location.service.LocationMetaService;
import com.marksandspencer.location.service.impl.LocationMetaServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.Test;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.File;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


public class LocationMetaControllerTest {

	private static final String META_SERVICE_PATH = "/api/meta/v1/";

	private static final String COUNT_PATH = META_SERVICE_PATH + "count";

	private static final String DATA_INTEGRITY_PATH = META_SERVICE_PATH + "data/integrity";

	private final String fromDateStr = "28-05-2018";

	private final String toDateStr = "29-05-2018";

	private final LocationIntegrityData defaultLocationIntegrityData = LocationMetaFactory.getLocationIntegrityData();

	private final LocationMetaService locationMetaService = mock(LocationMetaServiceImpl.class);

	public static final String QUERY_PARAM_FROMDATE = "fromDate";

	public static final String QUERY_PARAM_TODATE = "toDate";

	private static final String CONTRACT_RAML_RESPONSES_PATH = "contract/raml/responses/";

	private static final String CONTRACT_RAML_RESPONSES_GET_LOCATION_INTEGRITY_DATA_200_SCHEMA_JSON = CONTRACT_RAML_RESPONSES_PATH + "get-location-integrity-data-200.schema.json";

	private static final String APPLICATION_NAME_HEADER = "Application-Name";

	private static final String TEST_HEADER = "Test";

	@Before
	public void setup() {
		final MockMvcBuilder mocMvcBuilder = MockMvcBuilders.standaloneSetup(new LocationMetaController(locationMetaService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
		RestAssuredMockMvc.standaloneSetup(mocMvcBuilder);
	}

	@Test
	public void shouldGetLocationsCount() throws Exception {
		when(locationMetaService.getLocationsCount()).thenReturn(new LocationCountResponse(100L));

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
		.when()
				.get(COUNT_PATH)
		.then()
				.statusCode(SC_OK)
				.body("count", equalTo(100));
		verify(locationMetaService, times(1)).getLocationsCount();
	}

	@Test
	public void shouldReturnSuccessForLocationDataIntegrityCheck() throws Exception {
		File file = new File(Thread.currentThread().getContextClassLoader().getResource("test-data.csv").getFile());
		MockMultipartFile firstFile = new MockMultipartFile("data", "filename.txt", "text/plain", "5012068004376".getBytes());
		when(locationMetaService.reconcileLocationData(fromDateStr, toDateStr, firstFile)).thenReturn(defaultLocationIntegrityData);

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.multiPart(file)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
		.when()
				.post(DATA_INTEGRITY_PATH)
		.then()
				.statusCode(SC_OK);
	}

	@Test
	public void shouldReturnSuccessForLocationIntegrityDataListForDateRange() throws Exception {
		when(locationMetaService.getLocationIntegrityDataForDateRange(fromDateStr, toDateStr)).thenReturn(defaultLocationIntegrityData);

		given()
				.header(APPLICATION_NAME_HEADER, TEST_HEADER)
				.queryParam(QUERY_PARAM_FROMDATE, fromDateStr)
				.queryParam(QUERY_PARAM_TODATE, toDateStr)
		.when()
				.get(DATA_INTEGRITY_PATH)
		.then()
				.statusCode(SC_OK)
				.body(matchesJsonSchemaInClasspath(CONTRACT_RAML_RESPONSES_GET_LOCATION_INTEGRITY_DATA_200_SCHEMA_JSON));

		verify(locationMetaService, times(1)).getLocationIntegrityDataForDateRange(fromDateStr, toDateStr);
	}

}
