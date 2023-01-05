package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.configuration.DatabaseConfig;
import com.marksandspencer.stack.configuration.MqPrimaryConfig;
import com.marksandspencer.stack.domain.LocationGroupsPlaceHolder;
import com.marksandspencer.stack.domain.LocationPlaceholder;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.LocationRepository;
import com.marksandspencer.stack.repository.LocationsGroupsRepository;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.json.JSONException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;
import com.ibm.mq.jms.MQQueueConnectionFactory;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static com.marksandspencer.stack.helper.FileUtils.getDocumentFromFile;
import static com.marksandspencer.stack.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stack.helper.FileUtils.serialize;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.annotation.DirtiesContext;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;


/**
 * Tests for the MQ -> Webservice API connection.
 */
@ExtendWith(SpringExtension.class)
@DirtiesContext
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(classes = {ApplicationConfig.class, DatabaseConfig.class, MqPrimaryConfig.class})
public class StackTest {

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private static final String EXPECTED_RESULT_TIMES = "expected_result_times.json";

    private static final String EXPECTED_RESULT_GROUPS = "expected_result_groups.json";

    private static final String MESSAGE_XML_FILENAME = "sample-location.xml";

    private static final String MESSAGE_GROUPS_XML_FILENAME = "sample-location-groups.xml";

    private static final String FIELD_ID = "locationId";

    private static final String FIELD_LOCATION_ID_FOR_GROUPS = "ID";

    private static final String PATH_BASE = "/api/locations/v1/";

    private static final String PATH_ID = "id/";

    private static final String LOCATION_TIMES_PATH = "times/";

    private static final String LOCATION_GROUPS_PATH = "locationgroup/";

    private static final int POLLING_INTERVAL_MS = 1000;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${wait.time}")
    private int waitTime;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Autowired
    private JmsTemplate jmsTemplateI005;

    @Autowired
    private JmsTemplate jmsTemplateI006;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private LocationsGroupsRepository locationsGroupsRepository;

    @Autowired
    private HttpUtils httpUtils;

    private String baseApiPath;

    private JsonNode expected;

    private String expectedId;

    private Document document;

    private HttpResponse response;

    @BeforeEach
    public void setup() {
        baseApiPath = applicationConfig.getEndpoint() + PATH_BASE;
    }

    @AfterEach
    public void tearDown() {
        locationRepository.deleteById(expectedId);
        locationsGroupsRepository.deleteById(expectedId);
    }

    @Test
    public void shouldGetLocationWhenMessageIsPushedToMq() throws Exception {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        assertExpectedNotInDatabase();

        sendToI005Mq();
        pollRequests(PATH_ID + expectedId);

        assertResponseAsExpected();
    }

    @Test
    public void shouldGetLocationTimesWhenMessageIsPushedToMq() throws Exception {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_TIMES);

        assertExpectedNotInDatabase();

        sendToI005Mq();
        pollRequests(LOCATION_TIMES_PATH + expectedId);

        assertResponseAsExpected();
    }

    @Test
    public void shouldGetLocationGroupWhenMessageIsPushedToMq() throws Exception {

        useXmlFromFile(MESSAGE_GROUPS_XML_FILENAME);
        expectLocationGroupDataFromFile(EXPECTED_RESULT_GROUPS);

        assertExpectedNotInLocationGroupsDatabase();

        sendToI006Mq();
        pollRequests(LOCATION_GROUPS_PATH + expectedId);

        assertResponseAsExpected();
    }

    private void expectLocationGroupDataFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
        expectedId = getLocationIdForGroups();
    }

    private String getLocationIdForGroups() {
        return expected.get(FIELD_LOCATION_ID_FOR_GROUPS).asText();
    }

    private void sendToI006Mq() throws TransformerException {
        final String message = serialize(document);
        jmsTemplateI006.send(session -> session.createTextMessage(message));
    }

    private void expectFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
        expectedId = getLocationId();
    }

    private void useXmlFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        document = getDocumentFromFile(fileName);
    }

    private void sendToI005Mq() throws TransformerException {
        final String message = serialize(document);
        jmsTemplateI005.send(session -> session.createTextMessage(message));
    }

    private void pollRequests(final String path) throws InterruptedException, AuthenticationException, IOException {
        Instant start = getCurrentTime();
        Instant expired = start.plus(waitTime, ChronoUnit.SECONDS);

        System.out.println("Asleep");
        response = null;
        while (!isSuccessfulResponse() && expired.isAfter(getCurrentTime())) {
            logger.info("Inside while loop1");
            sendRequest(path);
            Thread.sleep(POLLING_INTERVAL_MS);
        }
        logger.info("Inside while loop2");
        System.out.println("Awake");
    }

    private Instant getCurrentTime() {
        return Instant.now();
    }

    private boolean isSuccessfulResponse() {
        return response != null && isResponseStatusSuccess();
    }

    private String getLocationId() {
        return expected.get(FIELD_ID).asText();
    }

    private void sendRequest(final String path) throws AuthenticationException, IOException {
        response = httpUtils.sendRequest(baseApiPath + path);
    }

    private void assertExpectedNotInDatabase() {
        Optional<LocationPlaceholder> optionalLocation = locationRepository.findById(expectedId);

        if (optionalLocation.isPresent()) {
            System.out.println("WARNING: Location '" + optionalLocation.get().getLocationId() + "' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...");
            locationRepository.deleteById(expectedId);
        }

        optionalLocation = locationRepository.findById(expectedId);
        assertThat(optionalLocation).isEmpty();
    }

    private void assertExpectedNotInLocationGroupsDatabase() {
        Optional<LocationGroupsPlaceHolder> optionalLocation = locationsGroupsRepository.findById(expectedId);

        if (optionalLocation.isPresent()) {
            System.out.println("WARNING: Location '" + optionalLocation.get().getLocationId() + "' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...");
            locationsGroupsRepository.deleteById(expectedId);
        }

        optionalLocation = locationsGroupsRepository.findById(expectedId);
        assertThat(optionalLocation).isEmpty();
    }

    private void assertResponseAsExpected() throws IOException, JSONException {
        assertResponseStatusIsSuccess();
        assertResponseFieldsAsExpected();
    }

    private void assertResponseStatusIsSuccess() {
        assertTrue(isResponseStatusSuccess());
    }

    private void assertResponseFieldsAsExpected() throws IOException, JSONException {
        final JsonNode json = getJsonFromHttpResponse(response);
        //  No extra attributes, and non-strict array ordering
        JSONAssert.assertEquals(expected.toString(), json.toString(), JSONCompareMode.NON_EXTENSIBLE);
    }

    private boolean isResponseStatusSuccess() {
        return response.getStatusLine().getStatusCode() == HttpStatus.OK.value();
    }

}
