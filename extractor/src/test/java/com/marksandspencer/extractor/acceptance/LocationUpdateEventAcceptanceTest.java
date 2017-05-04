package com.marksandspencer.extractor.acceptance;


import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.kafka.LocationKafkaListener;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.helper.FileUtils;
import com.marksandspencer.location.service.EventHubService;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Created by c2072347 on 20/04/2017.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class LocationUpdateEventAcceptanceTest {
    @Autowired
    private LocationKafkaListener listener;

    @Autowired
    private I005Parser i005Parser;

    @MockBean(name = "eventHubService")
    EventHubService eventHubService;

    @MockBean(name = "locationRepository")
    LocationRepository locationRepository;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    private static KafkaTemplate<Location, String> template;

    private final String locationFileName = "sample-location.xml";

    private final String updatedLocationFileName = "sample-location-updated.xml";

    private final String locationMessage = FileUtils.readFile(locationFileName);

    private final String mockedLocationId = getMockedLocation().getLocationId();

    private boolean slept = false;

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<Location, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @Test
    public void processKafkaMessageForNewProductShouldNotEmitEvents() throws Exception {
        when(locationRepository.findByLocationId(mockedLocationId)).thenReturn(null);
        putMessageOnKafka(topic, locationMessage);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        verify(eventHubService, never()).sendEvent(anyString());
    }

    @Test
    public void processKafkaMessageForExistingProductShouldEmitEvents() throws Exception {
        final String messageForLocationUpdate = FileUtils.readFile(updatedLocationFileName);
        when(locationRepository.findByLocationId(mockedLocationId)).thenReturn(getMockedLocation());
        putMessageOnKafka(topic, messageForLocationUpdate);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        verify(eventHubService).sendEvent(anyString());
    }

    @AfterClass
    public static void tearDownAfterClass() throws Exception {
        Thread.sleep(10000);
    }

    private void putMessageOnKafka(final String topic, final String message) throws Exception {
        if (!slept) {
            Thread.sleep(1000);
            slept = true;
        }
        template.send(topic, message);
    }

    private Location getMockedLocation() {
        final Location location = new Location();
        location.setLocationDescription("LIVERPOOL");
        location.setLocationId("5012068004376");
        location.setLocationName("LIVERPOOL");
        location.setLocationStatus("Open for Delivery");
        location.setLocationType("A");
        location.setCurrencyCode("GBP");
        return location;
    }

}

