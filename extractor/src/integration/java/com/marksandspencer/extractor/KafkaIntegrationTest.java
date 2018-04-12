package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.kafka.LocationExtractor;
import com.marksandspencer.extractor.repository.LocationRepository;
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

import javax.annotation.Resource;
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
 * Tests for the entire messaging pipeline, following a message from MQ to Kafka to MongoDB.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class KafkaIntegrationTest {

    private static final String FILE_NAME_SINGLE_LOCATION = "sample-location.xml";

    private static final String FILE_NAME_SINGLE_LOCATION_UPDATED = "sample-location-updated.xml";

    private static final String FILE_NAME_SINGLE_LOCATION_OUTDATED = "sample-location-outdated.xml";

    private static final String FILE_NAME_SINGLE_LOCATION_DUPLICATE_TIMESTAMP = "sample-location-duplicate.xml";

    private static final String FILE_NAME_THREE_LOCATIONS = "sample-multiple-locations.xml";

    private static final String FILE_NAME_THREE_LOCATIONS_UPDATED = "sample-multiple-locations-updated.xml";

    private static final String FILE_NAME_LOCATION_MISSING_HEADER = "sample-location-missing-header.xml";

    private static final String MESSAGE_ID = "58A21E99F2840C30E10080000A9020E8";

    private static final String NOT_DEFINED_MESSAGE_ID = "NotDefined";

    private static final String NOT_DEFINED_LAST_UPDATED_SOURCE = "1970-01-01T00:00:00Z";

    private static final String LAST_UPDATED_SOURCE_NEW_RECORD = "2017-02-17T14:24:13Z";

    private static final String LAST_UPDATED_SOURCE_UPDATED_RECORD = "2017-02-17T16:24:13Z";

    private static final String FILE_NAME_LOCATION_WITH_CUSTOMER_AND_STOCK_IND = "sample-loaction-with-customer-and-stock-ind.xml";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Resource
    private LocationRepository locationRepository;

    @Autowired
    private LocationExtractor locationExtractor;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private static KafkaTemplate<Location, String> template;

    private final List<LocationMessage> messages = new ArrayList<>();

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Location, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @After
    public void tearDown() {
        final Set<String> ids = getUniqueLocationIdsFromMessages();
        for (String id : ids) {
            //locationRepository.delete(id);
        }
    }

    @Test
    public void shouldAddLocationFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION);

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldUpdateLocationFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION);
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION_UPDATED);

        assertNumberOfRepositoryUpdates(2);
    }

    @Test
    public void putMultipleSitesOnKafkaSuccess() throws InterruptedException {
        addMessageFromFile(FILE_NAME_THREE_LOCATIONS);

        assertNumberOfRepositoryUpdates(3);
    }

    @Test
    public void shouldOnlyUpdateLocationsWithOldTimestampFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_THREE_LOCATIONS);
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION_UPDATED);
        addMessageFromFile(FILE_NAME_THREE_LOCATIONS_UPDATED);

        assertNumberOfRepositoryUpdates(6);
    }

    @Test
    public void shouldNotUpdateOutdatedLocationFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION);
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION_OUTDATED);

        assertNumberOfRepositoryUpdates(1);
    }

    @Test
    public void shouldUpdateDuplicateLocationFromKafkaMessage() throws InterruptedException {
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION);
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION_DUPLICATE_TIMESTAMP);

        assertNumberOfRepositoryUpdates(2);
    }

    @Test
    public void shouldHaveLocationHeaderDataFromKafkaResponseForNewLocation() throws InterruptedException {
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION);
        assertNumberOfRepositoryUpdates(1);
        assertValuesOfLocationHeaderResponseDataForNewRecord();

    }

    @Test
    public void shouldHaveLocationHeaderDataFromKafkaResponseForUpdatedLocation() throws InterruptedException {
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION);
        addMessageFromFile(FILE_NAME_SINGLE_LOCATION_UPDATED);

        assertNumberOfRepositoryUpdates(2);
        assertValuesOfLocationHeaderResponseDataForUpdatedRecord();

    }

    @Test
    public void shouldHaveDefaultValuesForLocationHeaderMissingDataFromKafka() throws InterruptedException {
        addMessageFromFile(FILE_NAME_LOCATION_MISSING_HEADER);

        assertNumberOfRepositoryUpdates(1);
        assertDefaultValuesOfLocationHeaderMissingData();

    }

    @Test
    public void shouldAddLocationFromKafkaMessageWithCustomer() throws InterruptedException {
        addMessageFromFile(FILE_NAME_LOCATION_WITH_CUSTOMER_AND_STOCK_IND);

        assertNumberOfRepositoryUpdates(1);
    }

    private void assertValuesOfLocationHeaderResponseDataForNewRecord() throws InterruptedException {
        final List<Location> locations = processMessagesIntoLocations();
        for (final Location location : locations) {
            assertThat(location.getMessageId()).isEqualTo(MESSAGE_ID);
            assertThat(location.getLastUpdatedSource().toString()).isEqualTo(LAST_UPDATED_SOURCE_NEW_RECORD);
            assertThat(location.getLastUpdated()).isNotNull();
        }

    }

    private void assertValuesOfLocationHeaderResponseDataForUpdatedRecord() throws InterruptedException {
        final List<Location> locations = processMessagesIntoLocations();
        for (final Location location : locations) {

            assertThat(location.getMessageId()).isEqualTo(MESSAGE_ID);
            assertThat(location.getLastUpdatedSource().toString()).isEqualTo(LAST_UPDATED_SOURCE_UPDATED_RECORD);
            assertThat(location.getLastUpdated()).isNotNull();
        }

    }

    private void assertDefaultValuesOfLocationHeaderMissingData() throws InterruptedException {
        final List<Location> locations = processMessagesIntoLocations();

        for (final Location location : locations) {
            assertThat(location.getMessageId()).isEqualTo(NOT_DEFINED_MESSAGE_ID);
            assertThat(location.getLastUpdatedSource().toString()).isEqualTo(NOT_DEFINED_LAST_UPDATED_SOURCE);
            assertThat(location.getLastUpdated()).isNotNull();
        }

    }

    private void assertNumberOfRepositoryUpdates(final int expectedUpdates) throws InterruptedException {
        final List<Location> locations = processMessagesIntoLocations();
        final Set<String> uniqueLocationNames = getUniqueLocationNames(locations);
        assertThat(uniqueLocationNames.size()).isEqualTo(expectedUpdates);
    }

    private void addMessageFromFile(final String fileName) {
        final LocationMessage message = buildLocationMessageFromFile(fileName);
        messages.add(message);
    }

    private LocationMessage buildLocationMessageFromFile(final String fileName) {
        final String fileContents = FileUtils.readFile(fileName);
        final SiteCdf siteCdf = getSiteCdfFromMessage(fileContents);
        final List<String> locationIds = getLocationIdsFromSites(siteCdf.getPayload().getSite());
        return new LocationMessage(locationIds, fileContents);
    }

    private SiteCdf getSiteCdfFromMessage(final String message) {
        return (SiteCdf) FileUtils.convertXmlStringToObject(message, SiteCdf.class);
    }

    private List<String> getLocationIdsFromSites(final List<SiteCdf.Site> sites) {
        return sites.stream().map(site -> getLocationIdFromSite(site)).collect(Collectors.toList());
    }

    private String getLocationIdFromSite(final SiteCdf.Site site) {
        return concatenateStrings(site.getIntlLocNo1(), site.getIntLocNo2(), site.getIntLocNoInd());
    }

    private String concatenateStrings(final String... strings) {
        return stringsHaveNullElements(strings) ? "" : Stream.of(strings).collect(Collectors.joining());
    }

    private boolean stringsHaveNullElements(final String... strings) {
        return Stream.of(strings).anyMatch(element -> element == null);
    }

    private List<Location> processMessagesIntoLocations() throws InterruptedException {
        final List<Location> locations = new ArrayList<>();
        for (final LocationMessage message : messages) {
            putMessageOnKafka(message.getMessage());
            locations.addAll(message.getLocationIds().stream().map(locationId -> findByLocationId(locationId)).collect(Collectors.toList()));
        }
        return locations;
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        locationExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        locationExtractor.resetLatch();
    }

    private Location findByLocationId(final String locationId) {
        return locationRepository.findByLocationId(locationId);
    }

    private Set<String> getUniqueLocationNames(final List<Location> locations) {
        return locations.stream().map(location -> location.getLocationName()).collect(Collectors.toSet());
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
