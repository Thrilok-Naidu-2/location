package com.marksandspencer.extractor;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.kafka.LocationGroupsExtractor;
import com.marksandspencer.extractor.repository.LocationGroupRepository;
import com.marksandspencer.helper.FileUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class LocationGroupAcceptanceTest {

    private static final String MESSAGE_CONTENT_WITH_ALL_REQUIRED_FIELDS = "messages/i0006-for-content-with-required-fields.xml";

    private static final String MESSAGE_CONTENT_WITH_INVALID_PARENT_GROUP = "messages/i0006-for-content-with-invalid-parent-group-field.xml";

    private static final String RESULT_CONTENT_WITH_ALL_REQUIRED_FIELDS = "results/result-for-content-with-required-fields.json";

    private static final String MESSAGE_WITH_MSGFN_005 = "messages/i0006-for-location-group-msgfn-005.xml";

    private static final String MESSAGE_WITH_MSGFN_005_1 = "messages/i0006-for-location-group-msgfn-005-1.xml";

    private static final String MESSAGE_WITH_MSGFN_003_DELETE = "messages/i0006-for-location-group-delete.xml";

    private static final String MESSAGE_WITH_MSGFN_009 = "messages/i0006-for-location-group-msgfn-009.xml";

    private static final String MESSAGE_WITH_MSGFN_UNDEFINED = "messages/i0006-for-location-group-msgfn-undefined.xml";

    private static final String locationGroupId = "ZROI";

    private static final Instant lastUpdatedSource = Instant.parse("2023-05-03T12:00:00Z");

    @Mock
    Appender<ILoggingEvent> appender;

    @Captor
    ArgumentCaptor<ILoggingEvent> captor;

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private LocationGroupRepository locationGroupRepository;

    @Autowired
    private LocationGroupsExtractor locationGroupsExtractor;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();


    private List<LocationGroupMessage> messages = new ArrayList<>();

    private List<LocationGroup> processedLocationGroupList = new ArrayList<>();


    @BeforeAll
    public static void doFirst() {
        System.setProperty("appender", "logstashConsoleAppender");
        System.setProperty("elasticSearchUrl", "");
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
        System.setProperty("kafka.bootstrap-server", KAFKA_CONTAINER_EXTENSION.getBootstrapServer());
    }

    @BeforeEach
    public void setUp() {
        KAFKA_CONTAINER_EXTENSION.createProducer();
        ch.qos.logback.classic.Logger logger = (ch.qos.logback.classic.Logger) LoggerFactory
                .getLogger(Logger.ROOT_LOGGER_NAME);

        logger.addAppender(appender);
    }

    @AfterEach
    public void tearDown() {
        locationGroupRepository.deleteAll();
    }

    @Test
    public void shouldProcessLocationGroupWithRequiredFields() throws Exception {
        sendMessage(MESSAGE_CONTENT_WITH_ALL_REQUIRED_FIELDS);
        assertStoredLocationGroupIsAs(RESULT_CONTENT_WITH_ALL_REQUIRED_FIELDS);
    }

    @Test
    public void shouldProcessLocationGroupByIgnoringInvalidParentGroupAndIncludingValidParentGroup() throws Exception {
        sendMessage(MESSAGE_CONTENT_WITH_INVALID_PARENT_GROUP);
        assertStoredLocationGroupIsAs(null);
    }

    @Test
    public void shouldDeleteLocationGroupMsgfnFieldSetForDeletion() throws InterruptedException {
        sendMessage(MESSAGE_WITH_MSGFN_005);
        Thread.sleep(3000);
        Optional<LocationGroup> locationGroup = locationGroupRepository.findById(locationGroupId);
//        List<LocationGroup> locationGroup1 = locationGroupRepository.findAll();
        System.out.println(locationGroup.get());
//        List <LocationGroup> locationGroups = locationGroupRepository.findAll();
//        assertTrue(locationGroupRepository.findById(locationGroupId).isPresent());
//        boolean b = locationGroup1.stream().anyMatch(locationGroup -> locationGroup.getLocationGroupId().equals(locationGroupId));
//        assertTrue(b);
        assertTrue(locationGroup.get().getLocationGroupId().equals(locationGroupId));
        sendMessage(MESSAGE_WITH_MSGFN_003_DELETE);
        Thread.sleep(3000);
        assertTrue(locationGroupRepository.findById(locationGroupId).isEmpty());
    }

    @Test
    public void shouldUpdateLocationGroupMsgfnFieldSetForCreateUpdate() throws InterruptedException {
        sendMessage(MESSAGE_WITH_MSGFN_005_1);
        Thread.sleep(3000);
        assertThat(locationGroupRepository.findById(locationGroupId).isPresent());
        LocationGroup locationGroup1 = findByLocationGroupId(locationGroupId);
        assertTrue(findByLocationGroupId(locationGroupId) != null);
        assertTrue(locationGroupRepository.findById(locationGroupId).isPresent());
//        LocationGroup locationGroup1 = findByLocationGroupId(locationGroupId);
//        assertThat(findByLocationGroupId(locationGroupId));
       sendMessage(MESSAGE_WITH_MSGFN_009);
        Thread.sleep(3000);
        assertEquals(locationGroupRepository.findById(locationGroupId).get().getLastUpdatedSource(), lastUpdatedSource);
//        LocationGroup locationGroup = findByLocationGroupId(locationGroupId);
//        assertEquals(locationGroup.getLastUpdatedSource(), lastUpdatedSource);
    }

    @Test
    public void assertionOfLogWhenMsgfnIsUndefined() throws InterruptedException {
        sendMessage(MESSAGE_WITH_MSGFN_UNDEFINED);
        String logmsg = "Not a valid operationType - UNDEFINED";
        verify(appender, atLeastOnce()).doAppend(captor.capture());
        assertTrue(
                captor.getAllValues().stream()
                        .filter(event -> Level.WARN.equals(event.getLevel()))
                        .map(ILoggingEvent::getFormattedMessage)
                        .anyMatch(logmsg::equals)
        );
    }

    private void assertStoredLocationGroupIsAs(String jsonFileName) throws URISyntaxException, IOException {
        LocationGroup result = getSingleResult();
        if (jsonFileName != null) {
            URL resource = this.getClass().getClassLoader().getResource(jsonFileName);
            ObjectMapper mapper = new ObjectMapper();
            LocationGroup expected = mapper.readValue(new File(resource.toURI()), LocationGroup.class);
            assertEquals(expected, result);
            assertThat(result.getLastUpdated()).isNotNull();
        } else {
            assertEquals(null, result);
        }
    }

    private LocationGroup getSingleResult() {
        assertEquals(1, processedLocationGroupList.size());
        return processedLocationGroupList.get(0);

    }

    private void sendMessage(String messageFileName) throws InterruptedException {
        addMessage(messageFileName);
        processMessagesInOrder();
    }

    private void processMessagesInOrder() throws InterruptedException {
        for (LocationGroupMessage message : messages) {
            putMessageOnKafka(message.getMessage());
            processedLocationGroupList.addAll(message.getLocationGroupIdList().stream().map(this::findByLocationGroupId).collect(Collectors.toList()));
        }
    }

    private void putMessageOnKafka(final String message) throws InterruptedException {
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
        locationGroupsExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        locationGroupsExtractor.resetLatch();
    }

    private LocationGroup findByLocationGroupId(final String locationGroupId) {
        return locationGroupRepository
                .findById(locationGroupId)
                .orElse(null);
    }

    private void addMessage(final String fileName) {
        final LocationGroupMessage message = buildLocationGroupMasterMessageFromFile(fileName);
        messages.add(message);
    }

    private LocationGroupMessage buildLocationGroupMasterMessageFromFile(final String fileName) {
        final String fileContent = FileUtils.readFile(fileName);
        final I0006Message i0006Message = (I0006Message) FileUtils.convertXmlStringToObject(fileContent, I0006Message.class);
        final List<String> locationGroupIdList = getLocationGroupIdsFromMessage(i0006Message.getPayload().getClsmas03().getIdocList());
        return new LocationGroupMessage(locationGroupIdList, fileContent);
    }

    private List<String> getLocationGroupIdsFromMessage(List<I0006Message.Idoc> idocList) {
        return idocList.stream().map(idoc -> idoc.getE1klahm().getClazz()).collect(Collectors.toList());
    }

    private static class LocationGroupMessage {

        private final List<String> locationGroupIdList;

        private final String message;

        public LocationGroupMessage(List<String> locationGroupIdList, String message) {
            this.locationGroupIdList = locationGroupIdList;
            this.message = message;
        }

        public List<String> getLocationGroupIdList() {
            return locationGroupIdList;
        }

        public String getMessage() {
            return message;
        }
    }
}
