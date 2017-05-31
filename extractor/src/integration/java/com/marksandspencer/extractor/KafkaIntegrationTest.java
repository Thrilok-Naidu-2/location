package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.kafka.LocationKafkaListener;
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
    private LocationKafkaListener listener;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private final String locationFileName = "sample-location.xml";

    private final String updatedLocationFileName = "sample-location-updated.xml";

    private final SiteCdf siteCdf = (SiteCdf) FileUtils.convertXmlFileToObject(locationFileName, SiteCdf.class);

    private final String locationMessage = FileUtils.readFile(locationFileName);

    private final String updatedLocationMessage = FileUtils.readFile(updatedLocationFileName);

    private static KafkaTemplate<Location, String> template;

    private static String locationId;

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Location, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @Before
    public void before() {
        locationId = retrieveLocationId();
    }

    @Test
    public void addKafkaMessageSuccess() throws Exception {
        putMessageOnKafka(topic, locationMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(400);
        assertThat(findByLocationId(locationId)).isNotNull();
    }

    @Test
    public void updateKafkaMessageSuccess() throws Exception {
        putMessageOnKafka(topic, locationMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
        Thread.sleep(300);

        final Location existingLocation = findByLocationId(locationId);
        putMessageOnKafka(topic, updatedLocationMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(400);
        final Location addedLocation = findByLocationId(locationId);
        assertThat(addedLocation).isNotNull();
        assertThat(addedLocation.getLocationName()).isNotEqualTo(existingLocation.getLocationName());
    }

    @After
    public void tearDown() {
        listener.resetLatch();
        locationRepository.delete(findByLocationId(locationId));
    }

    @AfterClass
    public static void tearDownAfterClass() throws Exception {
        Thread.sleep(10000);
    }

    private Location findByLocationId(final String locationId) {
        return locationRepository.findByLocationId(locationId);
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(2000);
        template.send(topic, message);
    }

    private String retrieveLocationId() {
        final SiteCdf.Site site = siteCdf.getPayload().getSite();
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
