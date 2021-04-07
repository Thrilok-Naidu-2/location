package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.configuration.UserConfig;
import com.marksandspencer.dataextract.domain.status.DataExtractStatus;
import com.marksandspencer.dataextract.domain.status.ExtractStatus;
import com.marksandspencer.dataextract.helper.ExtractTimeUtils;
import com.marksandspencer.dataextract.repository.DataExtractStatusRepository;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.test.utils.raml.RamlValidator;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.ValidatableResponse;
import org.json.JSONException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URLDecoder;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static com.marksandspencer.dataextract.domain.status.ExtractStatus.COMPLETED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.FAILED;
import static com.marksandspencer.dataextract.domain.status.ExtractStatus.STARTED;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public abstract class BaseExtractAcceptanceTests {

    protected static final int HTTP_CODE_OK = 200;

    protected static final int HTTP_CODE_CREATED = 201;

    protected static final int HTTP_CODE_ACCEPTED = 202;

    protected static final String STATUS_FIELD = "status";

    protected static final String RESOURCE_URL_FIELD = "resourceUrl";

    protected static final String STARTED_TIME_FIELD = "started";

    protected static final String EXPECTED_TIME_FIELD = "expected";

    protected static final String CREATED_TIME_FIELD = "created";

    protected static final String EXPIRY_TIME_FIELD = "expires";

    protected static final String ONGOING_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-ongoing-response.schema.json";

    protected static final String COMPLETED_RESPONSE_SCHEMA_JSON = "contract/raml/responses/get-dataextract-completed-response.schema.json";

    private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

    private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

    private static final String APPLICATION_NAME_HEADER = "Application-Name";

    private static final String TEST_HEADER = "Test";

    @LocalServerPort
    protected int port;

    @Autowired
    protected DataExtractStatusRepository dataExtractStatusRepository;

    protected abstract String getExtractName();

    protected abstract String getExtractPath();

    protected abstract URI getBaseUrl();

    protected abstract String getResourceUrlHead();

    protected abstract String getExtractContentSchemaJson();

    protected abstract int getExtractInterval();

    protected abstract String getExtractIntervalUnit();

    protected abstract int getEstimatedTimeToCreateInSec();

    protected abstract void assertContentValues(ValidatableResponse blobContent) throws JSONException;

    protected abstract void createTestEntities();

    protected abstract void deleteTestEntities();

    protected abstract void deleteAll();

    @Autowired
    private UserConfig userConfig;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() throws Exception {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @BeforeEach
    public void setup() {
        setAuthentication();
        deleteAll();
        buildTestFixture();
    }

    @AfterEach
    public void teardown() {
        clearUpTestFixure();
    }

    @Test
    public void shouldStartExtractionWhenFirstExtract() {
        givenFirstExtract();

        sendExtractRequestAndAssertStartedResponse();

        //Not to effect the subsequent tests
        waitForCompletion();
    }

    @Test
    public void shouldStartExtractionWhenExtractExpired() {
        givenExtractExpired();

        sendExtractRequestAndAssertStartedResponse();

        //Not to effect the subsequent tests
        waitForCompletion();
    }

    protected void sendExtractRequestAndAssertStartedResponse() {
        ValidatableResponse body =
                given()
                        .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                        .when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(ONGOING_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(STARTED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldNotifyAboutOngoingExtractionWhenExtractStarted() {
        givenExtractStarted();

        sendExtractRequestAndAssertInProgressResponse();
    }

    protected void sendExtractRequestAndAssertInProgressResponse() {
        ValidatableResponse body =
                given()
                        .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                        .when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_ACCEPTED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(ONGOING_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(ExtractStatus.IN_PROGRESS.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()));

        assertStartAndExpectedTime(body);
    }

    @Test
    public void shouldProvideValidBlobUrlInCompletedMessage() throws UnsupportedEncodingException, JSONException {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        ValidatableResponse completedMessage = sendExtractRequestAndAssertCompletedResponse();

        final String sasUri = getSasUri(completedMessage);

        ValidatableResponse blobContent =
                when()
                        .get(sasUri)
                .then()
                        .statusCode(HTTP_CODE_OK)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(getExtractContentSchemaJson()));

        assertContentValues(blobContent);
    }

    @Test
    public void shouldProvideCompletedMessageWhenExtractionCompletedAndNotExpired() {
        givenFirstExtract();

        startExtraction();

        waitForCompletion();

        sendExtractRequestAndAssertCompletedResponse();
    }

    protected ValidatableResponse sendExtractRequestAndAssertCompletedResponse() {
        ValidatableResponse completedMessage =
                given()
                        .header(APPLICATION_NAME_HEADER, TEST_HEADER)
                        .when()
                        .get(getPath())
                        .then()
                        .statusCode(HTTP_CODE_CREATED)
                        .body(JsonSchemaValidator.matchesJsonSchemaInClasspath(COMPLETED_RESPONSE_SCHEMA_JSON))
                        .body(STATUS_FIELD, is(COMPLETED.name()))
                        .body(RESOURCE_URL_FIELD, startsWith(getResourceUrlHead()));

        assertCreatedAndExpiryTime(completedMessage);

        return completedMessage;
    }

    protected void setAuthentication() {
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    protected void buildTestFixture() {
        createTestEntities();
        ensureStatusEmpty();
    }

    protected void clearUpTestFixure() {
        deleteTestEntities();
        ensureStatusEmpty();
    }

    protected String getPath() {
        String path = getBaseUrl() + ":" + port + getExtractPath();
        return path;
    }

    protected String getSasUri(ValidatableResponse body) throws UnsupportedEncodingException {
        final String sasUri = body.extract().path(RESOURCE_URL_FIELD);

        String decodedSasUri = URLDecoder.decode(sasUri, "UTF-8");

        return decodedSasUri;
    }

    protected void givenFirstExtract() {
        ensureStatusEmpty();
    }

    protected void givenExtractExpired() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getTimeOutsideInterval(), COMPLETED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    protected void givenExtractStarted() {
        ensureStatusEmpty();

        final DataExtractStatus dataExtractStatus  = new DataExtractStatus(getExtractName(), getCurrentTime(), STARTED);
        dataExtractStatusRepository.save(dataExtractStatus);
    }

    protected void ensureStatusEmpty() {
        final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
        if (dataExtractStatus != null) {
            dataExtractStatusRepository.deleteById(dataExtractStatus.getId());
        }
    }

    protected Instant getTimeOutsideInterval() {
        return Instant.now().minus(getExtractInterval() + 1, ExtractTimeUtils.getExtractIntervalUnit(getExtractIntervalUnit()));
    }

    protected Instant getCurrentTime() {
        return Instant.now();
    }

    protected void startExtraction() {
        sendExtractRequestAndAssertStartedResponse();
    }

    protected void waitForCompletion() {
        int estimatedTimeToCreateInSec = getEstimatedTimeToCreateInSec();
        Instant start = getCurrentTime();
        int waitingTimeInsSec = estimatedTimeToCreateInSec * 3;
        Instant expired = start.plus(waitingTimeInsSec, ChronoUnit.SECONDS);

        while (expired.isAfter(getCurrentTime())) {
            final DataExtractStatus dataExtractStatus  = dataExtractStatusRepository.findByExtractName(getExtractName());
            if (dataExtractStatus.getExtractStatus().equals(COMPLETED)) {
                return;
            } else if (dataExtractStatus.getExtractStatus().equals(FAILED)) {
                fail("Extract failed");
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
                fail("Waiting for extraction completion has been interrupted unexpectedly.");
            }
        }

        fail("Extraction has not completed within the expected time frame.");
    }

    protected void assertStartAndExpectedTime(ValidatableResponse body) {
        String started = body.extract().path(STARTED_TIME_FIELD);
        String expected = body.extract().path(EXPECTED_TIME_FIELD);

        Instant startedAt = Instant.parse(started);
        Instant expectedAt = Instant.parse(expected);

        assertEquals(getEstimatedTimeToCreateInSec(), ChronoUnit.SECONDS.between(startedAt, expectedAt));
    }

    protected void assertCreatedAndExpiryTime(ValidatableResponse body) {
        String created = body.extract().path(CREATED_TIME_FIELD);
        String expires = body.extract().path(EXPIRY_TIME_FIELD);

        Instant createdAt = Instant.parse(created);
        Instant expiresAt = Instant.parse(expires);

        assertEquals(getExtractInterval(), ExtractTimeUtils.getExtractIntervalUnit(getExtractIntervalUnit()).between(createdAt, expiresAt));
    }

    @Test
    public void shouldValidateRamlForApiConsole() {
        final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
        System.out.println("Validation results are " + validationResults);
        assertTrue(validationResults.isEmpty());
    }

}
