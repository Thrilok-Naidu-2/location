package com.marksandspencer.extractor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.kafka.LocationGroupsExtractor;
import com.marksandspencer.extractor.repository.LocationGroupMasterRepository;
import com.marksandspencer.helper.FileUtils;
import com.netflix.hystrix.Hystrix;

import org.junit.After;
import org.junit.AfterClass;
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
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit4.SpringRunner;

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
import static org.junit.Assert.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
public class LocationGroupAcceptanceTest {

    private static final String MESSAGE_CONTENT_WITH_ALL_REQUIRED_FIELDS = "messages/i0006-for-content-with-required-fields.xml";

    private static final String MESSAGE_CONTENT_WITH_INVALID_PARENT_GROUP = "messages/i0006-for-content-with-invalid-parent-group-field.xml";

    private static final String RESULT_CONTENT_WITH_ALL_REQUIRED_FIELDS = "results/result-for-content-with-required-fields.json";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private LocationGroupMasterRepository locationGroupMasterRepository;

    @Autowired
    private LocationGroupsExtractor locationGroupsExtractor;

    private static KafkaTemplate<LocationGroup, String> template;

    @ClassRule
    public static KafkaEmbedded embeddedKafka = new KafkaEmbedded(1, false);

    private List<LocationGroupMessage> messages = new ArrayList<>();

    private List<LocationGroup> processedLocationGroupList = new ArrayList<>();

    @BeforeClass
    public static void setUpBeforeClass() throws Exception {
        System.setProperty("kafka.bootstrap-server", embeddedKafka.getBrokersAsString());
        final Map<String, Object> senderProps = KafkaTestUtils.senderProps(embeddedKafka.getBrokersAsString());
        final DefaultKafkaProducerFactory<LocationGroup, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        template = new KafkaTemplate<>(pf);
    }

    @After
    public void tearDown() {

    }

    @AfterClass
    public static void tearDownAfterClass() {
        Hystrix.reset();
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
        return locationGroupMasterRepository.findOne(locationGroupId);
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
