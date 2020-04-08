package com.marksandspencer.location;

import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.configuration.UserConfig;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseBodyDifference;
import com.marksandspencer.utils.backwardcompatibility.model.ResponseDifference;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;

import static com.marksandspencer.utils.backwardcompatibility.compare.ResponseDiffUtil.compareResponses;
import static com.marksandspencer.utils.string.StringUtil.isNullOrEmpty;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.util.CollectionUtils.isEmpty;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("backwardcompatibility")
public class RegressionTest {
    private static final String GET_LOCATION_BY_LOCATION_NAME = "/api/locations/v1/search?locationName=WEST BRIDGFORD SF";

    private static final String GET_LOCATION_BY_LOCATION_ID = "/api/locations/v1/id/5012068013712";

    private static final String GET_ALL_LOCATIONS = "/api/locations/v1/listing";

    private static final String GET_ALL_LOCATIONS_BY_LOCATION_IDS = "/api/locations/v1/ids";

    private static final String GET_LOCATION_BY_SAP_SITE_CODE = "/api/locations/v1/details?sapSiteCode=2178";

    private static final String GET_ALL_LOCATIONS_BY_SAP_SITE_CODES = "/api/locations/v1/details/sapSiteCodes";

    private static final String BODY_POST_LOCATION_IDS_JSON = "{\"locationId\":[\"5012068021786\"]}";

    private static final String BODY_POST_SAP_SITE_CODES_JSON = "{\"sapSiteCode\":[\"2178\"]}";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    @Autowired
    private LocationConfig locationConfig;

    @Autowired
    private UserConfig userConfig;

    @Value("${primary.endpoint}")
    private String primaryHost;

    @LocalServerPort
    private int port;

    private String path;


    @BeforeEach
    public void doFirst() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
        path = locationConfig.getEndpoint() + ":" + port;
    }

    @Test
    void shouldGetLocationByLocationNameBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_LOCATION_BY_LOCATION_NAME);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_LOCATION_BY_LOCATION_NAME);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetLocationByLocationIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_LOCATION_BY_LOCATION_ID);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_LOCATION_BY_LOCATION_ID);

        System.out.println("candidate response is:"+candidateResponse.getBody().asString());
        System.out.println("primary response is :"+primaryResponse.getBody().asString());

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetAllLocationsBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_ALL_LOCATIONS);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_ALL_LOCATIONS);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetAllLocationsByLocationIdBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_LOCATION_IDS_JSON).post(path + GET_ALL_LOCATIONS_BY_LOCATION_IDS);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_LOCATION_IDS_JSON).post(primaryHost + GET_ALL_LOCATIONS_BY_LOCATION_IDS);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetLocationBySapSiteCodeBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).get(path + GET_LOCATION_BY_SAP_SITE_CODE);
        Response primaryResponse = given().config(relaxedValidationConfig).get(primaryHost + GET_LOCATION_BY_SAP_SITE_CODE);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    @Test
    void shouldGetAllLocationsBySapSiteCodesBeBackwardsCompatible() throws IOException {
        Response candidateResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_SAP_SITE_CODES_JSON).post(path + GET_ALL_LOCATIONS_BY_SAP_SITE_CODES);
        Response primaryResponse = given().config(relaxedValidationConfig).contentType(ContentType.JSON).body(BODY_POST_SAP_SITE_CODES_JSON).post(primaryHost + GET_ALL_LOCATIONS_BY_SAP_SITE_CODES);

        ResponseDifference responseDifference = compareResponses(primaryResponse, candidateResponse);
        assertBackwardsCompatibility(responseDifference);
    }

    private void assertBackwardsCompatibility(final ResponseDifference responseDifference) {
        ResponseBodyDifference responseBodyDifference = responseDifference.getResponseBodyDiff();
        if (!isEmpty(responseBodyDifference.getEntriesOnlyOnCandidate())) {
            System.out.println("Warning, Entries Only On Candidate: " + responseBodyDifference.getEntriesOnlyOnCandidate());
        }
        assertAll(
                () -> assertThat("HTTP status:" + responseDifference.getStatusDiff(), isNullOrEmpty(responseDifference.getStatusDiff())),
                () -> assertThat("Entries only on primary:" + responseBodyDifference.getEntriesOnlyOnPrimary(), isEmpty(responseBodyDifference.getEntriesOnlyOnPrimary())),
                () -> assertThat("Entries differing:" + responseBodyDifference.getEntriesDiffering(), isEmpty(responseBodyDifference.getEntriesDiffering()))
        );
    }
}
