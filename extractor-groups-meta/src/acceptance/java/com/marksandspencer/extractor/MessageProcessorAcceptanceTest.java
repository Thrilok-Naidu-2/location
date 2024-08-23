package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;
import com.marksandspencer.extractor.factory.LocationGroupsMetaDataFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.LocationGroupsMetaDataRepository;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
import org.apache.kafka.common.KafkaException;
import org.json.simple.parser.ParseException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessorAcceptanceTest {

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();

    @Resource
    private LocationGroupsMetaDataRepository locationGroupsMetaDataRepository;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener listener;


    private static final String CLSMAS03_MESSAGE = "messages/I0006_CLSMAS_Message.xml";

    private static final String CLFMAS01_MESSAGE = "messages/I0006_CLFMAS_Message.xml";

    private static final String CLFMAS01_MESSAGE_UPDATED = "messages/I0006_CLFMAS_Message_Updated.xml";

    @BeforeAll
    public static void setUpBeforeClass() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUpKafka() throws KafkaException {
        KAFKA_CONTAINER_EXTENSION.createProducer();
    }

    @AfterEach
    public void tearDown() {
        locationGroupsMetaDataRepository.deleteAll();
    }

    @Test
    public void testIfMetaDataIsCreatedForClsmas03() throws InterruptedException, ParseException {
        List<LocationGroupsMetaData> expectedMetaData = LocationGroupsMetaDataFactory.getClsmas03MetaDataList();
        addMessageFromFile(CLSMAS03_MESSAGE);
        List<LocationGroupsMetaData> actualMetaData = getProcessedMetaDataList();
        assertEquals(expectedMetaData.get(0).getId(), actualMetaData.get(0).getId());
        assertEquals(expectedMetaData.get(1).getId(), actualMetaData.get(1).getId());
    }

    @Test
    public void testIfMetaDataIsCreatedForClfmas01() throws InterruptedException, ParseException {
        List<LocationGroupsMetaData> expectedMetaData = LocationGroupsMetaDataFactory.getClfmas01MetaDataList();
        addMessageFromFile(CLFMAS01_MESSAGE);
        List<LocationGroupsMetaData> actualMetaData = getProcessedMetaDataList();
        assertEquals(expectedMetaData.get(0).getId(), actualMetaData.get(0).getId());
    }

    @Test
    public void testIfCountIsIncreasedForSplitMessages() throws InterruptedException, ParseException {
        List<LocationGroupsMetaData> expectedMetaData = LocationGroupsMetaDataFactory.getClfmas01MetaDataList();
        addMessageFromFile(CLFMAS01_MESSAGE);
        addMessageFromFile(CLFMAS01_MESSAGE);
        List<LocationGroupsMetaData> actualMetaData = getProcessedMetaDataList();
        assertEquals(expectedMetaData.get(0).getId(), actualMetaData.get(0).getId());
    }

    @Test
    public void testIfNewSiteIdIsAdded() throws InterruptedException, ParseException {
        List<LocationGroupsMetaData> expectedMetaData = LocationGroupsMetaDataFactory.getClfmas01MetaDataList();
        addMessageFromFile(CLFMAS01_MESSAGE);
        addMessageFromFile(CLFMAS01_MESSAGE_UPDATED);
        List<LocationGroupsMetaData> actualMetaData = getProcessedMetaDataList();
        assertEquals(expectedMetaData.get(0).getId(), actualMetaData.get(0).getId());
        assertEquals(expectedMetaData.get(0).getSiteId().get(0), actualMetaData.get(0).getSiteId().get(0));
        assertEquals(expectedMetaData.get(0).getSiteId().get(1), actualMetaData.get(0).getSiteId().get(1));
    }

    @Test
    public void testIfGroupNameDescriptionIsAddedForClsmas03() throws ParseException, InterruptedException {
        List<LocationGroupsMetaData> expectedMetaData = LocationGroupsMetaDataFactory.getClsmas03MetaDataList();
        addMessageFromFile(CLSMAS03_MESSAGE);
        List<LocationGroupsMetaData> actualMetaData = getProcessedMetaDataList();
        assertEquals(expectedMetaData.get(0).getId(), actualMetaData.get(0).getId());
        assertEquals(expectedMetaData.get(0).getGroupNameDescription(), actualMetaData.get(0).getGroupNameDescription());
        assertEquals(expectedMetaData.get(1).getId(), actualMetaData.get(1).getId());
        assertEquals(expectedMetaData.get(1).getGroupNameDescription(), actualMetaData.get(1).getGroupNameDescription());
    }

    private List<LocationGroupsMetaData> getProcessedMetaDataList() {
        return locationGroupsMetaDataRepository.findAll();
    }

    private void addMessageFromFile(final String fileName) throws InterruptedException, ParseException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
        listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }
}
