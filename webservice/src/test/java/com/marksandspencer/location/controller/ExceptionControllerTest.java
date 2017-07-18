package com.marksandspencer.location.controller;

import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.configuration.SecurityConfig;
import com.marksandspencer.location.service.LocationService;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.setup.StandaloneMockMvcBuilder;


import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.CoreMatchers.containsString;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class ExceptionControllerTest {

    @Autowired
    private LocationConfig locationConfig;

    @Autowired
    private SecurityConfig securityConfig;

    @LocalServerPort
    private int port;

    private String path;

    private LocationService locationService;

    private StandaloneMockMvcBuilder mockMvcBuilder;

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    /**
     * Pre-test method to prepare the database for the tests.
     */
    @Before
    public void setup() {
        path = locationConfig.getEndpoint() + ":" + port + "/api";
        final SecurityConfig.User user = securityConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    @Test()
    public void throwsUnauthorisedJson() {
		RestAssured.authentication = basic("wrong", "wrong");
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + "/locations/v1/listing")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }


    // new test xml not allowed as xml not supported for endpoints that implement paging
    @Test()
    public void throwsXmlNotAcceptable() {
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).get(path + "/locations/v1/listing")
                .then()
                .statusCode(HttpStatus.NOT_ACCEPTABLE.value());
    }

    @Test()
    public void testNoResourceFoundJson() {
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + "/wrong")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }


    @Test
    public void testNoMethodTypeJson() {
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).patch(path + "/locations/v1/id/locId")
                .then()
                .statusCode(HttpStatus.METHOD_NOT_ALLOWED.value())
                .header("Allow", containsString("GET"));
    }


}
