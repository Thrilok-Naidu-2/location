package com.marksandspencer.stack;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.stack.configuration.ApplicationConfig;
import com.marksandspencer.stack.domain.LocationGroupsPlaceHolder;
import com.marksandspencer.stack.domain.LocationPlaceholder;
import com.marksandspencer.stack.domain.group.event.LocationGroupsEvent;
import com.marksandspencer.stack.domain.location.TestOutputEvent;
import com.marksandspencer.stack.domain.times.TestLocationTimesEvent;
import com.marksandspencer.stack.helper.HttpUtils;
import com.marksandspencer.stack.repository.LocationRepository;
import com.marksandspencer.stack.repository.LocationsGroupsRepository;
import com.marksandspencer.test.utils.stacktest.EventsOutputCheck;
import com.marksandspencer.test.utils.stacktest.KubePodStatusCheck;
import io.kubernetes.client.util.KubeConfig;
import org.apache.http.HttpResponse;
import org.apache.http.auth.AuthenticationException;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.TopicPartition;
import org.json.JSONException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.TransformerException;
import java.io.FileReader;
import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import static com.marksandspencer.stack.helper.FileUtils.getDocumentFromFile;
import static com.marksandspencer.stack.helper.FileUtils.getJsonFromFile;
import static com.marksandspencer.stack.helper.JsonUtil.getJsonFromHttpResponse;

import static com.marksandspencer.stack.helper.FileUtils.serialize;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the Kafka -> Webservice API connection and event-generator all
 */
@ExtendWith(SpringExtension.class)
@DirtiesContext
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(classes = {ApplicationConfig.class})
public class StackTest {

    private static final String EXPECTED_RESULT_JSON_FILENAME = "expected_result.json";

    private static final String EXPECTED_RESULT_TIMES = "expected_result_times.json";

    private static final String EXPECTED_RESULT_GROUPS = "expected_result_groups.json";

    private static final String MESSAGE_XML_FILENAME = "sample-location.xml";

    private static final String MESSAGE_TIMES_XML_FILENAME = "sample-location-times.xml";

    private static final String MESSAGE_GROUPS_XML_FILENAME = "sample-location-groups.xml";

    private static final String FIELD_ID = "locationId";

    private static final String FIELD_LOCATION_ID_FOR_GROUPS = "ID";

    private static final String PATH_BASE = "/api/locations/v1/";

    private static final String PATH_ID = "id/";

    private static final String LOCATION_TIMES_PATH = "times/";

    private static final String LOCATION_GROUPS_PATH = "locationgroup/";

    private static final int POLLING_INTERVAL_MS = 1000;

    Logger logger = LoggerFactory.getLogger(StackTest.class);

    @Value("${wait.time}")
    private int waitTime;

    @Autowired
    private ApplicationConfig applicationConfig;

    @Value("#{'${stackTest.deploymentNames}'.split(',')}")
    private List<String> deploymentNames;

    @Value("${spring.kafka.sourceTopicLocation}")
    private String sourceTopicLocation;

    @Value("${spring.kafka.destinationTopicLocation}")
    private String destinationTopicLocation;

    @Value("${spring.kafka.sourceTopicLocationGroup}")
    private String sourceTopicLocationGroup;

    @Value("${spring.kafka.destinationTopicLocationGroup}")
    private String destinationTopicLocationGroup;

    @Value("${spring.kafka.sourceTopicLocationTimes}")
    private String sourceTopicLocationTimes;

    @Value("${spring.kafka.destinationTopicLocationTimes}")
    private String destinationTopicLocationTimes;

    private Consumer<String, String> locationConsumer;

    private Consumer<String, String> locationTimesConsumer;

    private Consumer<String, String> locationGroupConsumer;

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

    private String namespace = "esi-dev";

    private static final String locationId = "5012068052537";

    private static final String sapSiteCode = "5253";

    private static final String locationGroupId = "5012068000385";

    private static final String locationParentGroupId = "ZFIDIV";

    private static final String locationChildGroupId = "ZFDV08";

    private static final String locationTimesId = "5012068052537";

    private final KafkaTemplate<String, String> locationKafkaTemplate;

    private KubePodStatusCheck kubePodStatusCheck = new KubePodStatusCheck();

    private EventsOutputCheck eventsOutputCheck = new EventsOutputCheck();

    @Autowired
    public StackTest(KafkaTemplate<String, String> locationKafkaTemplate,
                     @Qualifier("locationConsumer") Consumer locationConsumer,
                     @Qualifier("locationTimesConsumer") Consumer locationTimesConsumer,
                     @Qualifier("locationGroupConsumer") Consumer locationGroupConsumer) {
        this.locationKafkaTemplate = locationKafkaTemplate;
        this.locationConsumer = locationConsumer;
        this.locationTimesConsumer = locationTimesConsumer;
        this.locationGroupConsumer = locationGroupConsumer;
    }

    @BeforeAll
    public void setUpEnvVars() throws IOException, InterruptedException {
        //If you have java version lower than 11.0.8 comment the podStatusCheck() function to avoid SSL error at runtime in local
        kubePodStatusCheck.podStatusCheck(KubeConfig.loadKubeConfig(new FileReader(System.getenv("DEV_KUBE_CONFIG_PATH"))), deploymentNames, namespace);
    }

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
    public void shouldGetLocationWhenMessageIsPushedToKafka() throws ParserConfigurationException, IOException, SAXException, TransformerException, InterruptedException, ExecutionException, JSONException, AuthenticationException {
        useXmlFromFile(MESSAGE_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_JSON_FILENAME);

        assertExpectedNotInDatabase();

        putMessageToKafka(sourceTopicLocation);
        pollKafkaTopicAndAssertEventData(eventsOutputCheck.checkForEventOutput(locationConsumer, destinationTopicLocation, 5, 15000, true), destinationTopicLocation);

        pollRequests(PATH_ID + expectedId);

        assertResponseAsExpected();
    }


    @Test
    public void shouldGetLocationTimesWhenMessageIsPushedToKafka() throws ParserConfigurationException, IOException, SAXException, TransformerException, InterruptedException, ExecutionException, JSONException, AuthenticationException {
        useXmlFromFile(MESSAGE_TIMES_XML_FILENAME);
        expectFromFile(EXPECTED_RESULT_TIMES);

        assertExpectedNotInDatabase();

        putMessageToKafka(sourceTopicLocationTimes);
        pollKafkaTopicAndAssertEventData(eventsOutputCheck.checkForEventOutput(locationTimesConsumer, destinationTopicLocationTimes, 5, 15000, true), destinationTopicLocationTimes);

        pollRequests(LOCATION_TIMES_PATH + expectedId);

        assertResponseAsExpected();
    }

    @Test
    public void shouldGetLocationGroupWhenMessageIsPushedToKafka() throws ParserConfigurationException, IOException, SAXException, TransformerException, InterruptedException, ExecutionException, JSONException, AuthenticationException {

        useXmlFromFile(MESSAGE_GROUPS_XML_FILENAME);
        expectLocationGroupDataFromFile(EXPECTED_RESULT_GROUPS);

        assertExpectedNotInLocationGroupsDatabase();

        putMessageToKafka(sourceTopicLocationGroup);
        pollKafkaTopicAndAssertEventData(eventsOutputCheck.checkForEventOutput(locationGroupConsumer, destinationTopicLocationGroup, 5, 15000, true), destinationTopicLocationGroup);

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

    private void expectFromFile(final String fileName) {
        expected = getJsonFromFile(fileName);
        expectedId = getLocationId();
    }

    private void useXmlFromFile(final String fileName) throws ParserConfigurationException, SAXException, IOException {
        document = getDocumentFromFile(fileName);
    }

    private void pollRequests(final String path) throws InterruptedException, AuthenticationException, IOException {
        Instant start = getCurrentTime();
        Instant expired = start.plus(waitTime, ChronoUnit.SECONDS);

        logger.info("Asleep");
        response = null;
        while (!isSuccessfulResponse() && expired.isAfter(getCurrentTime())) {
            sendRequest(path);
            Thread.sleep(POLLING_INTERVAL_MS);
        }
        logger.info("Awake");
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
            logger.info("WARNING: Location '" + optionalLocation.get().getLocationId() + "' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...");
            locationRepository.deleteById(expectedId);
        }

        optionalLocation = locationRepository.findById(expectedId);
        assertThat(optionalLocation).isEmpty();
    }

    private void assertExpectedNotInLocationGroupsDatabase() {
        Optional<LocationGroupsPlaceHolder> optionalLocation = locationsGroupsRepository.findById(expectedId);

        if (optionalLocation.isPresent()) {
            logger.info("WARNING: Location '" + optionalLocation.get().getLocationId() + "' left in db, probably from previous failed test. This should not have happened, please investigate the reason... Deleting now ...");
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

    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedLocationEvent, String destinationTopic) throws InterruptedException, IOException {

        assertNotNull(receivedLocationEvent.records(new TopicPartition(destinationTopic, 0)).get(0), "Location Event not sent");

        if (destinationTopic.equals(destinationTopicLocation)) {
            TestOutputEvent testOutputEvent = new ObjectMapper().readValue(receivedLocationEvent.records(new TopicPartition(destinationTopic, 0)).get(receivedLocationEvent.count() - 1).value(), TestOutputEvent.class);
            assertLocationEventData(testOutputEvent);
        } else if (destinationTopic.equals(destinationTopicLocationTimes)) {
            TestLocationTimesEvent testLocationTimesEvent = new ObjectMapper().readValue(receivedLocationEvent.records(new TopicPartition(destinationTopic, 0)).get(0).value(), TestLocationTimesEvent.class);
            assertLocationTimesEventData(testLocationTimesEvent);
        } else if (destinationTopic.equals(destinationTopicLocationGroup)) {
            LocationGroupsEvent locationGroupsEvent = new ObjectMapper().readValue(receivedLocationEvent.records(new TopicPartition(destinationTopic, 0)).get(0).value(), LocationGroupsEvent.class);
            assertLocationGroupEventData(locationGroupsEvent);
        }


    }

    private void assertLocationEventData(TestOutputEvent testOutputEvent) {
        assertEquals(locationId, testOutputEvent.getData().getLocationId());
        assertNotNull(testOutputEvent.getData());
        assertEquals(sapSiteCode, testOutputEvent.getData().getSapSiteCode());
    }

    private void assertLocationGroupEventData(LocationGroupsEvent locationGroupsEvent) {
        assertEquals(locationGroupId, locationGroupsEvent.getData().getLocationId());
        assertNotNull(locationGroupsEvent.getData());
        assertEquals(locationParentGroupId, locationGroupsEvent.getData().getParentGroups().get(0).getParentGroupId().toString());
        assertEquals(locationChildGroupId, locationGroupsEvent.getData().getParentGroups().get(0).getGroups().get(0).getGroupId());
    }

    private void assertLocationTimesEventData(TestLocationTimesEvent testLocationTimesEvent) {
        assertEquals(locationTimesId, testLocationTimesEvent.getData().getLocationId());
        assertNotNull(testLocationTimesEvent.getData());
    }

    private void putMessageToKafka(String sourceTopic) throws ExecutionException, InterruptedException, TransformerException {

        try {
            ProducerRecord<String, String> producerRecord = new ProducerRecord<>(sourceTopic, 0, null, serialize(document));
            Future<SendResult<String, String>> record = locationKafkaTemplate.send(producerRecord);
            locationKafkaTemplate.flush();
        } catch (Exception exception) {
            throw exception;
        }
    }

}