package com.marksandspencer.location;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.kafka.KafkaMessage;
import com.marksandspencer.location.kafka.Listener;
import com.marksandspencer.location.repository.LocationRepository;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import org.junit.*;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Tests for the entire messaging pipeline, following a message from MQ to Kafka to MongoDB
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class KafkaIntegrationTest {
    @Autowired
    private LocationRepository locationRepository;
    @Autowired
    private Listener listener;

    private final String TEST_FILENAME = "put-locations-locationId-200.xml";
    private final String TEST_ID = getLocationIdFromFile(TEST_FILENAME);
    private final String TEST_MESSAGE = getXMLFromFile(TEST_FILENAME);

    private static String topic = "topic1";

    private static KafkaTemplate<Location, String> template;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, true, topic);

    /**
     * Temporary setup for Kafka producer
     * To be replaced by MQ
     * @throws Exception
     */
    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("spring.kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        DefaultKafkaProducerFactory<Location, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @Before
    public void setup() throws Exception {
        // wait a bit for the container to start
        // the above is a direct quote from the spring docs. seriously.
        Thread.sleep(1000);
        template.send(topic, TEST_MESSAGE);
    }

    @Test
    public void addKafkaMessageSuccess() throws Exception {
        listener.getLatch().await(10000, TimeUnit.MILLISECONDS);
        assertThat(listener.getLatch().getCount()).isEqualTo(0);
        assertThat(findByLocationId(TEST_ID)).isNotNull();
    }

    @After
    public void tearDown() {
        locationRepository.delete(findByLocationId(TEST_ID));
    }

    private String getLocationIdFromFile(String fileName) {
        ClassLoader classLoader = getClass().getClassLoader();
        File file = new File(classLoader.getResource(fileName).getFile());
        XStream xStream = new XStream(new StaxDriver());
        xStream.processAnnotations(Location.class);
        xStream.ignoreUnknownElements();
        Location location = (Location) xStream.fromXML(file);
        return location.getLocationId();
    }

    private String getXMLFromFile(String fileName) {
        ClassLoader classLoader = getClass().getClassLoader();
        File file = new File(classLoader.getResource(fileName).getFile());
        StringBuilder builder = new StringBuilder();
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String currentLine;
            while ((currentLine = br.readLine()) != null) {
                builder.append(currentLine);
            }
        } catch (Exception e) {
            return null;
        }
        return builder.toString();
    }

    private Location findByLocationId(String locationId) {
        return locationRepository.findByLocationId(locationId);
    }
}
