package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.marksandspencer.extractor.domain.persistence.LocationTimes;
import com.marksandspencer.extractor.kafka.LocationTimesExtractor;
import com.marksandspencer.extractor.repository.LocationTimesRepository;
import com.marksandspencer.helper.FileUtils;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Note: this test requires a Mongo instances running on the default port (on the machine where the test is run).
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class LocationTimesExtractAcceptanceTest {

    private static final String MESSAGE_SEQUENCE_SINGLE_LOCATION_INITIAL = "messages/i005-for-sequence-single-location-initial.xml";

    private static final String MESSAGE_SEQUENCE_SINGLE_LOCATION_UPDATED = "messages/i005-for-sequence-single-location-updated.xml";

    private static final String MESSAGE_SEQUENCE_SINGLE_LOCATION_OUTDATED = "messages/i005-for-sequence-single-location-outdated.xml";

    private static final String MESSAGE_SEQUENCE_SINGLE_LOCATION_DUPLICATE = "messages/i005-for-sequence-single-location-duplicate.xml";

    private static final String MESSAGE_SEQUENCE_THREE_LOCATIONS_INITIAL = "messages/i005-for-sequence-multiple-locations-initial.xml";

    private static final String MESSAGE_SEQUENCE_THREE_LOCATIONS_UPDATED = "messages/i005-for-sequence-multiple-locations-updated.xml";

    private static final String MESSAGE_CONTENT_NO_DELIVERYTIME = "messages/i005-for-content-no-deliverytime.xml";

    private static final String MESSAGE_CONTENT_BASE_ONLY = "messages/i005-for-content-base-only.xml";

    private static final String MESSAGE_CONTENT_EMPTY_BASE_ONLY = "messages/i005-for-content-empty-base-only.xml";

    private static final String MESSAGE_CONTENT_WITH_SINGLE_EXCEPTION = "messages/i005-for-content-with-single-exception.xml";

    private static final String MESSAGE_CONTENT_WITH_MULTIPLE_EXCEPTIONS = "messages/i005-for-content-with-multiple-exceptions.xml";

    private static final String MESSAGE_CONTENT_WITH_PARTIAL_WEEK_EXCEPTION = "messages/i005-for-content-with-partial-week-exception.xml";

    private static final String MESSAGE_CONTENT_ZERO_TIME = "messages/i005-for-content-zero-time.xml";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private LocationTimesRepository locationTimesRepository;

    @Autowired
    private LocationTimesExtractor locationTimesExtractor;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<LocationTimes, String> template;

    private final List<LocationMessage> messages = new ArrayList<>();

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<LocationTimes, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @After
    public void tearDown() {
        final Set<String> ids = getUniqueLocationIdsFromMessages();
        for (String id : ids) {
            locationTimesRepository.delete(id);
        }
    }

    @Test
    public void shouldProcessNoDeliveryTime() throws InterruptedException {
        addMessageFromFile(MESSAGE_CONTENT_NO_DELIVERYTIME);

        sendMessages();

        //TODO add content check
    }

    @Test
    public void shouldProcessDeliveryTimeWithBaseOnly() throws InterruptedException {
        addMessageFromFile(MESSAGE_CONTENT_BASE_ONLY);

        sendMessages();

        //TODO add content check
    }

    @Test
    public void shouldProcessDeliveryTimeWithEmptyBaseOnly() throws InterruptedException {
        addMessageFromFile(MESSAGE_CONTENT_EMPTY_BASE_ONLY);

        sendMessages();

        //TODO add content check
    }

    @Test
    public void shouldProcessDeliveryTimeWithSingleException() throws InterruptedException {
        addMessageFromFile(MESSAGE_CONTENT_WITH_SINGLE_EXCEPTION);

        sendMessages();

        //TODO add content check
    }

    @Test
    public void shouldProcessDeliveryTimeWithMultipleExceptions() throws InterruptedException {
        addMessageFromFile(MESSAGE_CONTENT_WITH_MULTIPLE_EXCEPTIONS);

        sendMessages();

        //TODO add content check
    }

    @Test
    public void shouldProcessDeliveryTimeWithPartialWeekException() throws InterruptedException {
        addMessageFromFile(MESSAGE_CONTENT_WITH_PARTIAL_WEEK_EXCEPTION);

        sendMessages();

        //TODO add content check
    }

    @Test
    public void shouldProcessDeliveryTimeWithAllZeros() throws InterruptedException {
        addMessageFromFile(MESSAGE_CONTENT_ZERO_TIME);

        sendMessages();

        //TODO add content check
    }

    @Test
    public void shouldAddLocationTime() throws InterruptedException {
        addMessageFromFile(MESSAGE_SEQUENCE_SINGLE_LOCATION_INITIAL);

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldUpdateLocationTime() throws InterruptedException {
        addMessageFromFile(MESSAGE_SEQUENCE_SINGLE_LOCATION_INITIAL);
        addMessageFromFile(MESSAGE_SEQUENCE_SINGLE_LOCATION_UPDATED);

        assertNumberOfRepositoryUpdates(2);
    }

    @Test
    public void shouldNotUpdateOutdatedLocationTimes() throws InterruptedException {
        addMessageFromFile(MESSAGE_SEQUENCE_SINGLE_LOCATION_INITIAL);
        addMessageFromFile(MESSAGE_SEQUENCE_SINGLE_LOCATION_OUTDATED);

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldUpdateDuplicateLocationTimes() throws InterruptedException {
        addMessageFromFile(MESSAGE_SEQUENCE_SINGLE_LOCATION_INITIAL);
        addMessageFromFile(MESSAGE_SEQUENCE_SINGLE_LOCATION_DUPLICATE);

        assertNumberOfRepositoryUpdates(2);
    }

    @Test
    public void shouldAddLocationTimeForMultipleSites() throws InterruptedException {
        addMessageFromFile(MESSAGE_SEQUENCE_THREE_LOCATIONS_INITIAL);

        assertNumberOfRepositoryUpdates(3);
    }

    @Test
    public void shouldOnlyUpdateLocationTimesWithOldTimestamp() throws InterruptedException {
        addMessageFromFile(MESSAGE_SEQUENCE_THREE_LOCATIONS_INITIAL);
        addMessageFromFile(MESSAGE_SEQUENCE_SINGLE_LOCATION_UPDATED);
        addMessageFromFile(MESSAGE_SEQUENCE_THREE_LOCATIONS_UPDATED);

        assertNumberOfRepositoryUpdates(6);
    }

    private void assertNumberOfRepositoryUpdates(final int expectedUpdates) throws InterruptedException {
        final List<LocationTimes> locationTimes = processMessagesIntoLocationTimes();
        final Set<String> uniqueOpeningTimes = getUniqueOpeningTimes(locationTimes);
        assertThat(uniqueOpeningTimes.size()).isEqualTo(expectedUpdates);
    }

    private void addMessageFromFile(final String fileName) {
        final LocationMessage message = buildLocationMessageFromFile(fileName);
        messages.add(message);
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
        return sites.stream().map(site -> getLocationIdFromSite(site)).collect(Collectors.toList());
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

    private List<LocationTimes> processMessagesIntoLocationTimes() throws InterruptedException {
        final List<LocationTimes> locationTimes = new ArrayList<>();
        for (final LocationMessage message : messages) {
            putMessageOnKafka(message.getMessage());
            locationTimes.addAll(message.getLocationIds().stream().map(locationId -> findByLocationId(locationId)).collect(Collectors.toList()));
        }
        return locationTimes;
    }

    private void sendMessages() throws InterruptedException {
        for (LocationMessage message : messages) {
            putMessageOnKafka(message.getMessage());
        }
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        locationTimesExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        locationTimesExtractor.resetLatch();
    }

    private LocationTimes findByLocationId(final String locationId) {
        return locationTimesRepository.findOne(locationId);
    }

    private Set<String> getUniqueOpeningTimes(final List<LocationTimes> locationTimess) {
        return locationTimess.stream().map(location -> location.getTradingHours().getBase().getSunday().getOpeningTime().toString()).collect(Collectors.toSet());
    }

    private Set<String> getUniqueLocationIdsFromMessages() {
        final Set<String> ids = new HashSet<>();
        for (LocationMessage message : messages) {
            ids.addAll(message.getLocationIds());
        }
        return ids;
    }

    private class LocationMessage {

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
}
