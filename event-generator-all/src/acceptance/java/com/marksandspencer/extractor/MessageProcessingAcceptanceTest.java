package com.marksandspencer.extractor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.marksandspencer.extractor.domain.TestOutputEvent;
import com.marksandspencer.extractor.factory.OutputEventFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.parser.OutputEventParser;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.common.TopicPartition;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;

import org.skyscreamer.jsonassert.JSONAssert;
import org.skyscreamer.jsonassert.JSONCompareMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.beans.IntrospectionException;
import java.io.IOException;
import java.time.Duration;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

import static com.marksandspencer.utils.json.util.JsonUtil.getJsonNodeFromObject;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


@SpringBootTest
@ActiveProfiles("acceptanceTest")
@DirtiesContext
@ExtendWith(SpringExtension.class)
@TestPropertySource(properties = {"appender=logstashConsoleAppender", "elasticSearchUrl="})
public class MessageProcessingAcceptanceTest {

    private static final String SAMPLE_INPUT_EVENT = "input-event-sample.json";

    private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

    private static final String LOCATION_ID = "5012068007704";

    private static final String SCHEMA_ERROR = "OutputEvent format mismatch";

    private static final String OUTPUT_EVENT_SCHEMA = "output-event-schema.json";

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @Value("${kafka.source-event-topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${kafka.dest-event-topic}")
    private String outputEventTopic;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener locationListener;

    @Autowired
    private OutputEventParser outputEventParser;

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
    public void shouldSendLocationEvent() throws InterruptedException, IOException {

        Consumer<String, String> consumer = null;
        try {
            consumer = KAFKA_CONTAINER_EXTENSION.createConsumer();

            consumer.subscribe(Collections.singletonList(outputEventTopic));

            final String locationInputEvent = FileUtils.readFile(SAMPLE_INPUT_EVENT);
            putMessageOnKafka(topic, locationInputEvent);
            locationListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
            Thread.sleep(1000);


            final int giveUp = 1;
            int noRecordsCount = 0;
            while (true) {
                final ConsumerRecords<String, String> receivedLocationEvent = consumer.poll(Duration.ofMillis(1000));

                if (receivedLocationEvent.count() == 0) {
                    noRecordsCount++;
                    if (noRecordsCount > giveUp) {
                        logger.info("Failing the testcase as there are no records polled from consumer");
                        assertEquals(false, receivedLocationEvent.isEmpty());
                        break;
                    } else {
                        continue;
                    }
                }
                if (receivedLocationEvent.count() > 0) {
                    assertEquals(false, receivedLocationEvent.isEmpty());
                    pollKafkaTopicAndAssertEventData(receivedLocationEvent);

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


    private void pollKafkaTopicAndAssertEventData(final ConsumerRecords<String, String> receivedLocationEvent) throws InterruptedException, IOException {
        //Assert event is sent when the new message is received
        assertNotNull(receivedLocationEvent.records(new TopicPartition(outputEventTopic, 0)).get(0), "Location Event not sent");
        TestOutputEvent testOutputEvent = new ObjectMapper().readValue(receivedLocationEvent.records(new TopicPartition(outputEventTopic, 0)).get(0).value(), TestOutputEvent.class);
        assertStatusEventData(testOutputEvent);
    }

    private void assertStatusEventData(TestOutputEvent outputEvent) {
        testOutputEventSchema(outputEvent);
        assertEquals(ID, outputEvent.getId());
        assertNotNull(outputEvent.getData());
        assertEquals(LOCATION_ID, outputEvent.getData().getLocationId());
    }

    private void testOutputEventSchema(TestOutputEvent outputEvent) {

        final JsonNode eventOutputJson = getJsonNodeFromObject(outputEvent);
        TestOutputEvent expectedLocationEvent = OutputEventFactory.buildOutputEvent();
        final JsonNode expectedEventOutputJson = getJsonNodeFromObject(expectedLocationEvent);

        try {
            assertThat(SCHEMA_ERROR, eventOutputJson.toString(), matchesJsonSchemaInClasspath(OUTPUT_EVENT_SCHEMA));
            JSONAssert.assertEquals(expectedEventOutputJson.toString(), eventOutputJson.toString(), JSONCompareMode.NON_EXTENSIBLE);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }
}
