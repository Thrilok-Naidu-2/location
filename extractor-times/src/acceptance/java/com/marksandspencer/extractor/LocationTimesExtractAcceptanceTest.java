package com.marksandspencer.extractor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.marksandspencer.extractor.domain.persistence.LocationTimes;
import com.marksandspencer.extractor.kafka.LocationTimesExtractor;
import com.marksandspencer.extractor.repository.LocationTimesRepository;
import com.marksandspencer.helper.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Note: this test requires a Mongo instances running on the default port (on the machine where the test is run).
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("test")
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class LocationTimesExtractAcceptanceTest {

    private static final String MESSAGE_SEQUENCE_SINGLE_LOCATION_INITIAL = "messages/i005-for-sequence-single-location-initial.xml";

    private static final String MESSAGE_SEQUENCE_SINGLE_LOCATION_UPDATED = "messages/i005-for-sequence-single-location-updated.xml";

    private static final String MESSAGE_SEQUENCE_SINGLE_LOCATION_OUTDATED = "messages/i005-for-sequence-single-location-outdated.xml";

    private static final String MESSAGE_SEQUENCE_SINGLE_LOCATION_DUPLICATE = "messages/i005-for-sequence-single-location-duplicate.xml";

    private static final String MESSAGE_SEQUENCE_THREE_LOCATIONS_INITIAL = "messages/i005-for-sequence-multiple-locations-initial.xml";

    private static final String MESSAGE_SEQUENCE_THREE_LOCATIONS_UPDATED = "messages/i005-for-sequence-multiple-locations-updated.xml";

    private static final String MESSAGE_CONTENT_NO_TRADING_HOURS = "messages/i005-for-content-no-trading-hours.xml";

    private static final String MESSAGE_CONTENT_BASE_ONLY = "messages/i005-for-content-base-only.xml";

    private static final String MESSAGE_CONTENT_BASE_ONLY_DAY_NOT_SET = "messages/i005-for-content-base-only-day-not-set.xml";

    private static final String MESSAGE_CONTENT_BASE_ONLY_WITH_MISSING_DATA = "messages/i005-for-content-base-only-with-missing-data.xml";

    private static final String MESSAGE_CONTENT_EMPTY_BASE_ONLY = "messages/i005-for-content-empty-base-only.xml";

    private static final String MESSAGE_CONTENT_WITH_SINGLE_EXCEPTION = "messages/i005-for-content-with-single-exception.xml";

    private static final String MESSAGE_CONTENT_WITH_SINGLE_EXCEPTION_WITH_MISSING_DATA = "messages/i005-for-content-with-single-exception-with-missing-data.xml";

    private static final String MESSAGE_CONTENT_WITH_MULTIPLE_EXCEPTIONS = "messages/i005-for-content-with-multiple-exceptions.xml";

    private static final String MESSAGE_CONTENT_WITH_MULTIPLE_EXCEPTIONS_WITH_MISSING_DATE = "messages/i005-for-content-with-multiple-exceptions-with-missing-date.xml";

    private static final String MESSAGE_CONTENT_WITH_PARTIAL_WEEK_EXCEPTION = "messages/i005-for-content-with-partial-week-exception.xml";

    private static final String MESSAGE_CONTENT_ZERO_TIME = "messages/i005-for-content-zero-time.xml";

    private static final String RESULT_CONTENT_NO_TRADING_HOURS = "results/result-for-content-no-trading-hours.json";

    private static final String RESULT_CONTENT_BASE_ONLY = "results/result-for-content-base-only.json";

    private static final String RESULT_CONTENT_BASE_ONLY_WITH_MISSING_DATA = "results/result-for-content-base-only-with-missing-data.json";

    private static final String RESULT_CONTENT_BASE_ONLY_DAY_NOT_SET = "results/result-for-content-base-only-day-not-set.json";

    private static final String RESULT_CONTENT_EMPTY_BASE_ONLY = "results/result-for-content-empty-base-only.json";

    private static final String RESULT_CONTENT_WITH_SINGLE_EXCEPTION_WITH_MISSING_DATA = "results/result-for-content-with-single-exception-with-missing-data.json";

    private static final String RESULT_CONTENT_WITH_SINGLE_EXCEPTION = "results/result-for-content-with-single-exception.json";

    private static final String RESULT_CONTENT_WITH_MULTIPLE_EXCEPTIONS = "results/result-for-content-with-multiple-exceptions.json";

    private static final String RESULT_CONTENT_WITH_MULTIPLE_EXCEPTIONS_WITH_MISSING_DATE = "results/result-for-content-with-multiple-exceptions-with-missing-date.json";

    private static final String RESULT_CONTENT_WITH_PARTIAL_WEEK_EXCEPTION = "results/result-for-content-with-partial-week-exception.json";

    private static final String RESULT_CONTENT_ZERO_TIME = "results/result-for-content-zero-time.json";

    private static final String MESSAGE_CONTENT_WITH_MISSING_HEADER_DATA = "messages/i005-for-content-missing-header.xml";

    private static final String RESULT_CONTENT_WITH_MISSING_HEADER_DATA = "results/result-for-content-missing-header.json";


    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private LocationTimesRepository locationTimesRepository;

    @Autowired
    private LocationTimesExtractor locationTimesExtractor;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private static KafkaTemplate<LocationTimes, String> template;

    private List<LocationMessage> messages = new ArrayList<>();

    private List<LocationTimes> processedLocationTimes = new ArrayList<>();

    private KafkaTemplate<LocationTimes, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<LocationTimes, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public static void doFirst() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
    }

    @BeforeEach
    public  void setUp() {
        this.template = buildKafkaTemplate();
        this.template.setDefaultTopic(topic);
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueLocationIdsFromMessages();
        for (String id : ids) {
            locationTimesRepository.deleteById(id);
        }
    }

    @Test
    public void shouldProcessNoTradingHours() throws Exception {
        sendMessage(MESSAGE_CONTENT_NO_TRADING_HOURS);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_NO_TRADING_HOURS);
    }

    @Test
    public void shouldProcessDeliveryTimeWithEmptyBaseOnly() throws Exception {
        sendMessage(MESSAGE_CONTENT_EMPTY_BASE_ONLY);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_EMPTY_BASE_ONLY);
    }

    @Test
    public void shouldProcessDeliveryTimeWithBaseOnly() throws Exception {
        sendMessage(MESSAGE_CONTENT_BASE_ONLY);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_BASE_ONLY);
    }

    @Test
    public void shouldProcessDeliveryTimeWithBaseOnlyWhenADayNotSet() throws Exception {
        sendMessage(MESSAGE_CONTENT_BASE_ONLY_DAY_NOT_SET);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_BASE_ONLY_DAY_NOT_SET);
    }

    @Test
    public void shouldProcessDeliveryTimeWithBaseOnlyWithMissingData() throws Exception {
        sendMessage(MESSAGE_CONTENT_BASE_ONLY_WITH_MISSING_DATA);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_BASE_ONLY_WITH_MISSING_DATA);
    }

    @Test
    public void shouldProcessDeliveryTimeWithSingleException() throws Exception {
        sendMessage(MESSAGE_CONTENT_WITH_SINGLE_EXCEPTION);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_WITH_SINGLE_EXCEPTION);
    }

    @Test
    public void shouldProcessDeliveryTimeWithSingleExceptionWithMissingData() throws Exception {
        sendMessage(MESSAGE_CONTENT_WITH_SINGLE_EXCEPTION_WITH_MISSING_DATA);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_WITH_SINGLE_EXCEPTION_WITH_MISSING_DATA);
    }

    @Test
    public void shouldProcessDeliveryTimeWithMultipleExceptions() throws Exception {
        sendMessage(MESSAGE_CONTENT_WITH_MULTIPLE_EXCEPTIONS);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_WITH_MULTIPLE_EXCEPTIONS);
    }

    @Test
    public void shouldProcessDeliveryTimeWithMultipleExceptionsWithMissingDate() throws Exception {
        sendMessage(MESSAGE_CONTENT_WITH_MULTIPLE_EXCEPTIONS_WITH_MISSING_DATE);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_WITH_MULTIPLE_EXCEPTIONS_WITH_MISSING_DATE);
    }

    @Test
    public void shouldProcessDeliveryTimeWithPartialWeekException() throws Exception {
        sendMessage(MESSAGE_CONTENT_WITH_PARTIAL_WEEK_EXCEPTION);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_WITH_PARTIAL_WEEK_EXCEPTION);
    }

    @Test
    public void shouldProcessDeliveryTimeWithAllZeros() throws Exception {
        sendMessage(MESSAGE_CONTENT_ZERO_TIME);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_ZERO_TIME);
    }

    @Test
    public void shouldBeAbleToAddTradingHours() throws Exception {
        shouldProcessNoTradingHours();
        reset();
        shouldProcessDeliveryTimeWithSingleException();
    }

    @Test
    public void shouldBeAbleToRemoveTradingHours() throws Exception {
        shouldProcessDeliveryTimeWithSingleException();
        reset();
        shouldProcessNoTradingHours();
    }

    @Test
    public void shouldBeAbleToAddExceptions() throws Exception {
        shouldProcessDeliveryTimeWithBaseOnly();
        reset();
        shouldProcessDeliveryTimeWithMultipleExceptions();
    }

    @Test
    public void shouldBeAbleToRemoveExceptions() throws Exception {
        shouldProcessDeliveryTimeWithMultipleExceptions();
        reset();
        shouldProcessDeliveryTimeWithBaseOnly();
    }

    @Test
    public void shouldBeAbleToChangeExceptionsToMore() throws Exception {
        shouldProcessDeliveryTimeWithPartialWeekException();
        reset();
        shouldProcessDeliveryTimeWithMultipleExceptions();
    }

    @Test
    public void shouldBeAbleToChangeExceptionsToLess() throws Exception {
        shouldProcessDeliveryTimeWithMultipleExceptions();
        reset();
        shouldProcessDeliveryTimeWithPartialWeekException();
    }

    @Test
    public void shouldAddLocationTime() throws InterruptedException {
        addMessage(MESSAGE_SEQUENCE_SINGLE_LOCATION_INITIAL);

        processMessagesInOrder();

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldUpdateLocationTime() throws InterruptedException {
        addMessage(MESSAGE_SEQUENCE_SINGLE_LOCATION_INITIAL);
        addMessage(MESSAGE_SEQUENCE_SINGLE_LOCATION_UPDATED);

        processMessagesInOrder();

        assertNumberOfRepositoryUpdates(2);
    }

    @Test
    public void shouldNotUpdateOutdatedLocationTimes() throws InterruptedException {
        addMessage(MESSAGE_SEQUENCE_SINGLE_LOCATION_INITIAL);
        addMessage(MESSAGE_SEQUENCE_SINGLE_LOCATION_OUTDATED);

        processMessagesInOrder();

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldUpdateDuplicateLocationTimes() throws InterruptedException {
        addMessage(MESSAGE_SEQUENCE_SINGLE_LOCATION_INITIAL);
        addMessage(MESSAGE_SEQUENCE_SINGLE_LOCATION_DUPLICATE);

        processMessagesInOrder();

        assertNumberOfRepositoryUpdates(2);
    }

    @Test
    public void shouldAddLocationTimeForMultipleSites() throws InterruptedException {
        addMessage(MESSAGE_SEQUENCE_THREE_LOCATIONS_INITIAL);

        processMessagesInOrder();

        assertNumberOfRepositoryUpdates(3);
    }

    @Test
    public void shouldOnlyUpdateLocationTimesWithOldTimestamp() throws InterruptedException {
        addMessage(MESSAGE_SEQUENCE_THREE_LOCATIONS_INITIAL);
        addMessage(MESSAGE_SEQUENCE_SINGLE_LOCATION_UPDATED);
        addMessage(MESSAGE_SEQUENCE_THREE_LOCATIONS_UPDATED);

        processMessagesInOrder();

        assertNumberOfRepositoryUpdates(6);
    }

    @Test
    public void shouldProcessWithDefaultValuesForMissingHeaderData() throws Exception {
        sendMessage(MESSAGE_CONTENT_WITH_MISSING_HEADER_DATA);
        assertStoredLocationTimeIsAs(RESULT_CONTENT_WITH_MISSING_HEADER_DATA);
    }

    private void assertNumberOfRepositoryUpdates(final int expectedUpdates) throws InterruptedException {
        Set<LocalTime> uniqueStartTimes = getUniqueStartTimes(processedLocationTimes);
        assertThat(uniqueStartTimes.size()).isEqualTo(expectedUpdates);
    }

    private void addMessage(final String fileName) {
        final LocationMessage message = buildLocationMessageFromFile(fileName);
        messages.add(message);
    }

    private void reset() {
        messages.clear();
        processedLocationTimes.clear();
    }

    private LocationMessage buildLocationMessageFromFile(final String fileName) {
        final String fileContent = FileUtils.readFile(fileName);
        final I005Message i005Message = unmarshalMessage(fileContent);
        final List<String> locationIds = getLocationIdsFromSites(i005Message.getPayload().getSite());
        return new LocationMessage(locationIds, fileContent);
    }

    private I005Message unmarshalMessage(final String message) {
        return (I005Message) FileUtils.convertXmlStringToObject(message, I005Message.class);
    }

    private List<String> getLocationIdsFromSites(final List<I005Message.Site> sites) {
        return sites.stream().map(this::getLocationIdFromSite).collect(Collectors.toList());
    }

    private String getLocationIdFromSite(final I005Message.Site site) {
        return concatenateStrings(site.getIntlLocNo1(), site.getIntLocNo2(), site.getIntLocNoInd());
    }

    private String concatenateStrings(final String... strings) {
        return stringsHaveNullElements(strings) ? "" : Stream.of(strings).collect(Collectors.joining());
    }

    private boolean stringsHaveNullElements(final String... strings) {
        return Stream.of(strings).anyMatch(element -> element == null);
    }

    private void processMessagesInOrder() throws InterruptedException {
        for (LocationMessage message : messages) {
            putMessageOnKafka(message.getMessage());
            processedLocationTimes.addAll(message.getLocationIds().stream().map(this::findByLocationId).collect(Collectors.toList()));
        }
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        locationTimesExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        locationTimesExtractor.resetLatch();
    }

    private LocationTimes findByLocationId(final String locationId) {
        return locationTimesRepository
                .findById(locationId)
                .orElse(null);
    }

    private Set<LocalTime> getUniqueStartTimes(final List<LocationTimes> locationTimes) {
        return locationTimes.stream().map(location -> location.getTradingHours().getBase().getSunday().getStart()).distinct().collect(Collectors.toSet());
    }

    private Set<String> getUniqueLocationIdsFromMessages() {
        return messages.stream().map(LocationMessage::getLocationIds).flatMap(Collection::stream).distinct().collect(Collectors.toSet());
    }

    private static class LocationMessage {

        private final List<String> locationIds;

        private final String message;

        public LocationMessage(final List<String> locationIds, final String message) {
            this.locationIds = locationIds;
            this.message = message;
        }

        public List<String> getLocationIds() {
            return locationIds;
        }

        public String getMessage() {
            return message;
        }
    }

    private void sendMessage(String messageFileName) throws InterruptedException {
        addMessage(messageFileName);
        processMessagesInOrder();
    }

    private void assertStoredLocationTimeIsAs(String jsonFileName) throws URISyntaxException, IOException {
        LocationTimes result = getSingleResult();

        ObjectMapper mapper = new ObjectMapper();

        URL resource = this.getClass().getClassLoader().getResource(jsonFileName);

        LocationTimes expected = mapper.readValue(new File(resource.toURI()), LocationTimes.class);

        assertEquals(expected, result);

        assertThat(result.getTradingHours().getLastUpdated()).isNotNull();
    }

    private LocationTimes getSingleResult() {
        assertEquals(1, processedLocationTimes.size());
        return processedLocationTimes.get(0);
    }

    //Left here because very useful when adding new testcases
    private String getSingleResultAsJson() throws JsonProcessingException {
        return asJson(getSingleResult());
    }

    protected String asJson(LocationTimes response) throws JsonProcessingException {
        return new ObjectMapper().writeValueAsString(response);
    }
}
