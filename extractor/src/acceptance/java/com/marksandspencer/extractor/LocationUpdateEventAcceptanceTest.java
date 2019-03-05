package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.persistence.LocationStatus;
import com.marksandspencer.extractor.kafka.LocationExtractor;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.helper.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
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

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("test")
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
@DirtiesContext
public class LocationUpdateEventAcceptanceTest {

    @Autowired
    private LocationExtractor listener;

    @Autowired
    private I005Parser i005Parser;

    @MockBean(name = "locationRepository")
    private LocationRepository locationRepository;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private static KafkaTemplate<Location, String> template;

    private final String locationFileName = "sample-location.xml";

    private final String updatedLocationFileName = "sample-location-updated.xml";

    private final String locationMessage = FileUtils.readFile(locationFileName);

    private final String mockedLocationId = getMockedLocation().getLocationId();

    private KafkaTemplate<Location, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<Location, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public static void doFirst() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
    }

    @BeforeEach
    public void setUp() {
        this.template = buildKafkaTemplate();
        this.template.setDefaultTopic(topic);
    }

    @Test
    public void processKafkaMessageForNewLocationShouldNotEmitEvents() throws Exception {
        when(locationRepository.findByLocationId(mockedLocationId)).thenReturn(null);
        putMessageOnKafka(topic, locationMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(300);
    }



    @Test
    public void processKafkaMessageForExistingLocationShouldEmitEvents() throws Exception {
        final String messageForLocationUpdate = FileUtils.readFile(updatedLocationFileName);
        when(locationRepository.findByLocationId(mockedLocationId)).thenReturn(getMockedLocation());
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        Thread.sleep(500);
    }

    @AfterEach
    public void tearDown() throws Exception {
        Thread.sleep(10000);
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        Thread.sleep(5000);
        template.send(topic, message);
    }

    private Location getMockedLocation() {
        final Location location = new Location();
        location.setLocationDescription("LIVERPOOL");
        location.setLocationId("5012068004396");
        location.setSapSiteCode("0439");
        location.setLocationName("LIVERPOOL");
        location.setLocationStatus(new LocationStatus());
        location.setCurrencyCode("GBP");
        location.setLanguage("EN");
        location.setOperatorId("N0100007");
        return location;
    }

}