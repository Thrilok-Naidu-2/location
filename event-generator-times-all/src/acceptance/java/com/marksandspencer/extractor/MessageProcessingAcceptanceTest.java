package com.marksandspencer.extractor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.TestLocationTimesEvent;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.KafkaException;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@ActiveProfiles("acceptanceTest")
@ExtendWith(SpringExtension.class)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessingAcceptanceTest {

    private static final String SAMPLE_INPUT_EVENT = "input-event-sample.json";

    private static final String ID = "8263DB97B3000000012B022C0100296E5A1004ED4AEBACEF02435B95C9F214FF914FBB463C5F6964003C35303132303638303034333736000004";

    private static final String EXPECTED_LOCATION_ID = "5012068004376";

    private static final String EXPECTED_IDOC_NO = "AGO8LhELHa2NI3F7x7TgrYOYxOxR";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String OUTPUT_EVENT_SCHEMA = "output-event-schema.json";

    private static final String INVALID_OUTPUT_EVENT_SAMPLE = "output-event-sample-invalid.json";


    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @Value("${kafka.source-event-topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${kafka.dest-event-topic}")
    private String locationTimesOutputEventTopic;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener locationTimesListener;


    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @BeforeAll
    public static void doFirst() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    @Test
    public void shouldSendLocationTimesEvent() throws KafkaException {

        Consumer<String, String> consumer = null;
        try {
            consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();
            consumer.subscribe(Collections.singletonList(locationTimesOutputEventTopic));

            final String locationTimesInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
            putMessageOnKafka(topic, locationTimesInputEvent);
            locationTimesListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);

            final int giveUp = 10;
            int noRecordsCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedLocationTimesEvent = consumer.poll(Duration.ofMillis(1000));

                if (receivedLocationTimesEvent.count() == 0) {
                    noRecordsCount++;
                    if (noRecordsCount > giveUp) {
                        logger.info("Failing the testcase as there are no records polled from consumer");
                        assertEquals(false, receivedLocationTimesEvent.isEmpty());
                        break;
                    } else {
                        continue;
                    }
                }
                if (receivedLocationTimesEvent.count() > 0) {
                    assertEquals(receivedLocationTimesEvent.isEmpty(), false);
                    pollKafkaTopicAndAssertEventData(receivedLocationTimesEvent);

                    consumer.commitAsync();
                    break;
                }
            }
        } catch (InterruptedException interruptedException) {
            logger.info("InterruptedException : {}", interruptedException.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            logger.info("Exception : {}", exception.getMessage());
        } finally {
            if (consumer != null) {
                consumer.close();
            }
        }
    }

    private void putMessageOnKafka(final String topic, final String message) throws InterruptedException {
        Thread.sleep(5000);
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
    }


    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedLocationTimesEvent) throws InterruptedException, IOException {
        //Assert event is sent when the new message is received
        assertNotNull(receivedLocationTimesEvent.records(new TopicPartition(locationTimesOutputEventTopic, 0)).get(0), "LocationTimes Event not sent");
        TestLocationTimesEvent locationTimesEvent = new ObjectMapper().readValue(receivedLocationTimesEvent.records(new TopicPartition(locationTimesOutputEventTopic, 0)).get(0).value(), TestLocationTimesEvent.class);
        assertEventData(locationTimesEvent);

    }


    private void assertEventData(TestLocationTimesEvent locationTimesEvent) {


        testOutputEventSchema(locationTimesEvent);
        assertEquals(ID, locationTimesEvent.getId());
        assertNotNull(locationTimesEvent.getData());
        assertEquals(EXPECTED_LOCATION_ID, locationTimesEvent.getData().getLocationId());
        assertEquals(EXPECTED_IDOC_NO, locationTimesEvent.getIdoc());
    }


    private void testOutputEventSchema(TestLocationTimesEvent locationTimesEvent) {

        final JsonNode eventOutputJson = getJsonNodeFromObject(locationTimesEvent);


        try {
            assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testCompareInvalidOutputEventWithValidSchema() {
        final JsonNode invalidEventOutputJson = FileUtils.getJsonFromFile(INVALID_OUTPUT_EVENT_SAMPLE);  // output event without specversion and ID
        assertThat(invalidEventOutputJson.toString(), not(matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA)));

    }
}
