package com.marksandspencer.location;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.kafka.KafkaMessage;
import com.marksandspencer.location.kafka.Listener;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.repository.MongoTestRepo;
import org.junit.*;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.test.rule.KafkaEmbedded;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.context.junit4.SpringRunner;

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
    private MongoTestRepo locationRepository;
    @Autowired
    private Listener listener;

    private final String TEST_MESSAGE = "The Example Integration Test Message";

    private static String topic = "topic1";

    private static KafkaTemplate<KafkaMessage, String> template;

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
        DefaultKafkaProducerFactory<KafkaMessage, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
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
        assertThat(findByMessage(TEST_MESSAGE)).hasSize(1);
    }

    @After
    public void tearDown() {
        locationRepository.delete(findByMessage(TEST_MESSAGE));
    }

    private List<KafkaMessage> findByMessage(String message) {
        return locationRepository.findByMessage(message);
    }
}
