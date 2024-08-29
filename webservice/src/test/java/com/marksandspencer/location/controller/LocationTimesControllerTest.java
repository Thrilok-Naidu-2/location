package com.marksandspencer.location.controller;

import com.marksandspencer.location.exception.NoLocationTimesFoundException;
import com.marksandspencer.location.handler.exception.RestResponseEntityExceptionHandler;
import com.marksandspencer.location.service.LocationTimesService;
import com.marksandspencer.location.service.impl.LocationTimesServiceImpl;
import com.marksandspencer.location.testdata.LocationTimesTestDataFactory;
import com.mongodb.MongoException;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.setup.StandaloneMockMvcBuilder;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.module.mockmvc.RestAssuredMockMvc.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class LocationTimesControllerTest {

    private static final String LOCATION_PATH = "/api/locations/v1/times/";

    private final String mockedLocationId = "5012068013798";

    private final String message = "message";

    private LocationTimesService locationTimesService;

    private StandaloneMockMvcBuilder mockMvcBuilder;

    @BeforeEach
    public void setup() {
        locationTimesService = mock(LocationTimesServiceImpl.class);
        mockMvcBuilder = MockMvcBuilders.standaloneSetup(new LocationTimesController(locationTimesService)).setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);
    }


    @Test
    public void shouldGetLocationTimesForJson() {
        when(locationTimesService.getLocationTimesById(mockedLocationId)).thenReturn(LocationTimesTestDataFactory.getDefaultLocationTimes());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(HttpStatus.SC_OK).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/responses/get-location-times-200.schema.json"));
    }

    @Test
    public void shouldGetNotAcceptableForGetLocationTimesByIdForXml() {
        given().accept(MediaType.APPLICATION_XML_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(HttpStatus.SC_NOT_ACCEPTABLE);
    }

    @Test
    public void shouldGet404ForUnavailableLocationTimesByLocationId() {
        when(locationTimesService.getLocationTimesById(mockedLocationId)).thenThrow(new NoLocationTimesFoundException("No locationTimes with location ID " + mockedLocationId + " found."));

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(HttpStatus.SC_NOT_FOUND).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }

    @Test
    public void shouldGetGenericInternalServerErrorFromCustomExceptionHandler() {
        String errorMessage = "test error message that should be hidden from client but logged";
        when(locationTimesService.getLocationTimesById(anyString())).thenThrow(new MongoException(errorMessage));


        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(HttpStatus.SC_INTERNAL_SERVER_ERROR).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"))
                .and().body(message, containsString(org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase()))
                .and().body(message, not(containsString(errorMessage)));
    }

    @Test
    public void shouldGetErrorFromResponseEntityExceptionHandler() {
        when(locationTimesService.getLocationTimesById(anyString())).thenThrow(new AsyncRequestTimeoutException());

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE)
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"))
                .and().body(message, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()))
        ;
    }

    @Test
    public void shouldGetErrorWithDetailFromCustomExceptionHandler() {
        String errorMessage = "test error message that should be returned to client in body";
        when(locationTimesService.getLocationTimesById(anyString())).thenThrow(new NoLocationTimesFoundException(errorMessage));

        given().accept(MediaType.APPLICATION_JSON_VALUE).standaloneSetup(mockMvcBuilder)
                .when().get(LOCATION_PATH + mockedLocationId).then().statusCode(HttpStatus.SC_NOT_FOUND).assertThat()
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"))
                .assertThat().body(message, containsString("Error Reference"))
                .and().body(message, containsString(errorMessage));
    }


}