package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.kafka.LocationExtractor;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.helper.FileUtils;
import org.junit.After;
import org.junit.AfterClass;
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
import java.util.Map;
import java.util.concurrent.TimeUnit;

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

    private final String locationFileName = "sample-location.xml";

    private final String updatedLocationFileName = "sample-location-updated.xml";

    private final String multipleLocationsFileName = "sample-multiple-locations.xml";

    private final String outdatedLocationFileName = "sample-location-outdated.xml";

    private final String duplicateLocationFileName = "sample-location-duplicate.xml";

    private final SiteCdf siteCdf = (SiteCdf) FileUtils.convertXmlFileToObject(locationFileName, SiteCdf.class);

    private final SiteCdf multiSiteCdf = (SiteCdf) FileUtils.convertXmlFileToObject(multipleLocationsFileName, SiteCdf.class);

    private final String locationMessage = FileUtils.readFile(locationFileName);

    private final String updatedLocationMessage = FileUtils.readFile(updatedLocationFileName);

    private final String multipleLocationsMessage = FileUtils.readFile(multipleLocationsFileName);

    private final String outdatedLocationMessage = FileUtils.readFile(outdatedLocationFileName);

    private final String duplicateLocationMessage = FileUtils.readFile(duplicateLocationFileName);

    private static KafkaTemplate<Location, String> template;

    private static String locationId;

    // These locationIds are for the multiple sites xml
    private static String locationIdOne;

    private static String locationIdTwo;

    private static String locationIdThree;

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Location, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @Before
    public void before() {
        locationId = retrieveLocationId(siteCdf.getPayload().getSite().get(0));
        locationIdOne = retrieveLocationId(multiSiteCdf.getPayload().getSite().get(0));
        locationIdTwo = retrieveLocationId(multiSiteCdf.getPayload().getSite().get(1));
        locationIdThree = retrieveLocationId(multiSiteCdf.getPayload().getSite().get(2));
    }

    @Test
    public void shouldAddLocationFromKafkaMessage() throws Exception {
        putBaseMessageOnKafka();
        assertThat(findByLocationId(locationId)).isNotNull();
    }

    @Test
    public void shouldUpdateLocationFromKafkaMessage() throws Exception {
        putBaseMessageOnKafka();

        final Location existingLocation = findByLocationId(locationId);
        putMessageOnKafka(topic, updatedLocationMessage);
        final Location addedLocation = findByLocationId(locationId);
        assertThat(addedLocation).isNotNull();
        assertThat(addedLocation.getLocationName()).isNotEqualTo(existingLocation.getLocationName());
    }

    @Test
    public void putMultipleSitesOnKafkaSuccess() throws Exception {
        putMessageOnKafka(topic, multipleLocationsMessage);
        listener.resetLatch();

        final Location locationOne = findByLocationId(locationIdOne);
        final Location locationTwo = findByLocationId(locationIdTwo);
        final Location locationThree = findByLocationId(locationIdThree);

        assertThat(locationOne).isNotNull();
        assertThat(locationTwo).isNotNull();
        assertThat(locationThree).isNotNull();

//        assertThat(locationOne.getLocationName())
    }

    @Test
    public void shouldNotUpdateOutdatedLocationFromKafkaMessage() throws Exception {
        putBaseMessageOnKafka();
        final Location existingLocation = findByLocationId(locationId);
        putMessageOnKafka(topic, outdatedLocationMessage);
        final Location addedLocation = findByLocationId(locationId);
        assertThat(addedLocation).isNotNull();
        assertThat(addedLocation.getLocationName()).isEqualTo(existingLocation.getLocationName());
    }

    @Test
    public void shouldNotUpdateDuplicateLocationFromKafkaMessage() throws Exception {
        putBaseMessageOnKafka();
        final Location existingLocation = findByLocationId(locationId);
        putMessageOnKafka(topic, duplicateLocationMessage);
        final Location addedLocation = findByLocationId(locationId);
        assertThat(addedLocation).isNotNull();
        assertThat(addedLocation.getLocationName()).isEqualTo(existingLocation.getLocationName());
    }

    @After
    public void tearDown() {
        listener.resetLatch();
        try {
            locationRepository.delete(findByLocationId(locationId));
            locationRepository.delete(findByLocationId(locationIdOne));
            locationRepository.delete(findByLocationId(locationIdTwo));
            locationRepository.delete(findByLocationId(locationIdThree));
        } catch (IllegalArgumentException ex) {
            System.out.println("location not exist");
        }
    }

    @AfterClass
    public static void tearDownAfterClass() throws Exception {
        Thread.sleep(10000);
    }

    private void putBaseMessageOnKafka() throws Exception {
        putMessageOnKafka(topic, locationMessage);
        listener.resetLatch();
    }

    private Location findByLocationId(final String locationId) {
        return locationRepository.findByLocationId(locationId);
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(5000);
        template.send(topic, message);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(400);
    }

    private String retrieveLocationId(final SiteCdf.Site site) {
//        final SiteCdf.Site site = siteCdf.getPayload().getSite().get(0);
        final String intlLocNo2 = site.getIntLocNo2();
        final String intlLocNo1 = site.getIntlLocNo1();
        final String intLocNoInd = site.getIntLocNoInd();
        if (intlLocNo1 != null && intlLocNo2 != null && intLocNoInd != null) {
            return intlLocNo1 + intlLocNo2 + intLocNoInd;
        } else {
            return "";
        }
    }
}
