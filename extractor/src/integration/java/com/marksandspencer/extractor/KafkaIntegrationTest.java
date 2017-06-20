package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.kafka.LocationExtractor;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.helper.FileUtils;
import org.junit.After;
import org.junit.Before;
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
import java.util.HashMap;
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

    @Resource
    private LocationRepository locationRepository;

    @Autowired
    private LocationExtractor listener;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private final static String FILE_NAME_SINGLE_LOCATION = "sample-location.xml";

    private final static String FILE_NAME_SINGLE_LOCATION_UPDATED = "sample-location-updated.xml";

    private final static String FILE_NAME_SINGLE_LOCATION_OUTDATED = "sample-location-outdated.xml";

    private final static String FILE_NAME_SINGLE_LOCATION_DUPLICATE_TIMESTAMP = "sample-location-duplicate.xml";

    private final static String FILE_NAME_MULTIPLE_LOCATIONS = "sample-multiple-locations.xml";

    private final static String[] FILE_NAMES = { FILE_NAME_SINGLE_LOCATION, FILE_NAME_SINGLE_LOCATION_UPDATED, FILE_NAME_SINGLE_LOCATION_OUTDATED,
            FILE_NAME_SINGLE_LOCATION_DUPLICATE_TIMESTAMP, FILE_NAME_MULTIPLE_LOCATIONS };

    private final static HashMap<String, LocationMessage> FILE_CONTENTS = new HashMap<>();

    private static KafkaTemplate<Location, String> template;

    private final List<LocationMessage> messages = new ArrayList<>();

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Location, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @Before
    public void before() {
        for (final String fileName : FILE_NAMES) {
            final String message = FileUtils.readFile(fileName);
            final SiteCdf siteCdf = getSiteCdfFromMessage(message);
            final List<String> locationIds = siteCdf.getPayload().getSite().stream().map(site -> retrieveLocationId(site)).collect(Collectors.toList());
            final LocationMessage locationMessage = new LocationMessage(locationIds, message);
            FILE_CONTENTS.put(fileName, locationMessage);
        }
    }

    private SiteCdf getSiteCdfFromMessage(final String message) {
        return (SiteCdf) FileUtils.convertXmlStringToObject(message, SiteCdf.class);
    }

    @Test
    public void shouldAddLocationFromKafkaMessage() throws Exception {
        addMessage(FILE_CONTENTS.get(FILE_NAME_SINGLE_LOCATION));
        assertProcessedMessagesIsUpdate();
    }

    @Test
    public void shouldUpdateLocationFromKafkaMessage() throws Exception {
        addMessage(FILE_CONTENTS.get(FILE_NAME_SINGLE_LOCATION));
        addMessage(FILE_CONTENTS.get(FILE_NAME_SINGLE_LOCATION_UPDATED));

        assertProcessedMessagesIsUpdate();
    }

    @Test
    public void putMultipleSitesOnKafkaSuccess() throws Exception {
        addMessage(FILE_CONTENTS.get(FILE_NAME_MULTIPLE_LOCATIONS));

        assertProcessedMessagesIsUpdate();
    }

    @Test
    public void shouldNotUpdateOutdatedLocationFromKafkaMessage() throws Exception {
        addMessage(FILE_CONTENTS.get(FILE_NAME_SINGLE_LOCATION));
        addMessage(FILE_CONTENTS.get(FILE_NAME_SINGLE_LOCATION_OUTDATED));

        assertProcessedMessagesDoNotUpdate();
    }

    @Test
    public void shouldNotUpdateDuplicateLocationFromKafkaMessage() throws Exception {
        addMessage(FILE_CONTENTS.get(FILE_NAME_SINGLE_LOCATION));
        addMessage(FILE_CONTENTS.get(FILE_NAME_SINGLE_LOCATION_DUPLICATE_TIMESTAMP));

        assertProcessedMessagesDoNotUpdate();
    }

    @After
    public void tearDown() {
        listener.resetLatch();
        Set<String> ids = new HashSet<>();
        for (LocationMessage message : messages) {
            ids.addAll(message.getLocationIds());
        }
        for (String id : ids) {
            locationRepository.delete(findByLocationId(id));
        }
    }


    private List<Location> processMessagesIntoLocations() throws InterruptedException {
        final List<Location> locations = new ArrayList<>();
        for (final LocationMessage message : messages) {
            putMessageOnKafka(message.getMessage());
            locations.addAll(message.getLocationIds().stream().map(locationId -> findByLocationId(locationId)).collect(Collectors.toList()));
        }
        return locations;
    }

    private void assertProcessedMessagesIsUpdate() throws InterruptedException {
        final List<Location> locations = processMessagesIntoLocations();
        final Set<String> uniqueLocationNames = getUniqueLocationNames(locations);
        assertThat(uniqueLocationNames.size()).isEqualTo(locations.size());
    }

    private void assertProcessedMessagesDoNotUpdate() throws InterruptedException {
        final List<Location> locations = processMessagesIntoLocations();
        final Set<String> uniqueLocationNames = getUniqueLocationNames(locations);
        assertThat(uniqueLocationNames.size()).isEqualTo(1);
    }

    private Set<String> getUniqueLocationNames(final List<Location> locations) {
        return locations.stream().map(location -> location.getLocationName()).collect(Collectors.toSet());
    }

    private Location findByLocationId(final String locationId) {
        return locationRepository.findByLocationId(locationId);
    }

    private void addMessage(final LocationMessage message) throws Exception {
        messages.add(message);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }

    private String retrieveLocationId(final SiteCdf.Site site) {
        return concatenateStrings(site.getIntlLocNo1(), site.getIntLocNo2(), site.getIntLocNoInd());
    }

    private String concatenateStrings(String... strings) {
        return streamHasNullElements(Stream.of(strings)) ? "" : Stream.of(strings).collect(Collectors.joining());
    }

    private boolean streamHasNullElements(Stream<?> stream) {
        return stream.anyMatch(element -> element == null);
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
