package com.marksandspencer.extractor;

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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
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

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("test")
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class LocationGroupAcceptanceTest {

    private static final String MESSAGE_CONTENT_WITH_ALL_REQUIRED_FIELDS = "messages/i0006-for-content-with-required-fields.xml";

    private static final String MESSAGE_CONTENT_WITH_INVALID_PARENT_GROUP = "messages/i0006-for-content-with-invalid-parent-group-field.xml";

    private static final String RESULT_CONTENT_WITH_ALL_REQUIRED_FIELDS = "results/result-for-content-with-required-fields.json";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private LocationGroupRepository locationGroupRepository;

    @Autowired
    private LocationGroupsExtractor locationGroupsExtractor;

    private static KafkaTemplate<LocationGroup, String> template;

    @Autowired
    public EmbeddedKafkaBroker embeddedKafka;

    private List<LocationGroupMessage> messages = new ArrayList<>();

    private List<LocationGroup> processedLocationGroupList = new ArrayList<>();

    private KafkaTemplate<LocationGroup, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<LocationGroup, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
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

    @AfterEach
    public void tearDown() {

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
        template.send(topic, message);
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
