package com.marksandspencer.extractor;

import factory.LocationGroupsMetaDataFactory;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;
import com.marksandspencer.extractor.handler.DataIntegrityHandler;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.I0882Parser;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.processor.LocationGroupsDataIntegrityProcessor;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.LocationGroupsMetaDataRepository;
import com.marksandspencer.utils.files.FileUtils;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@ActiveProfiles("acceptanceTest")
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
public class MessageProcessingAcceptanceTest {

    public static final String FILE_NAME_MDINTERFACE_MISSING = "I0882_for_I0006_without_MdInterface.xml";

    private static final String FILE_NAME_MDHEADER_MISSING = "I0882_for_I0006_without_MdHeader.xml";

    private static final String MISSING_SITEID_ERROR = "Site IDs: [1055] not found in IDOC numbers: [0000002661880509] at offsets: [1001]";

    private static final String MISSING_CLASS_ERROR = "Group Name-Description(s): [ZINT046-SFH] not found in IDOC numbers: [0000002637544151] at offsets: [1000]";

    public static final String FILE_NAME_SAMPLE = "I0882_for_I0006_CLFMAS.xml";

    public static final String CLSMAS_SAMPLE = "I0882_for_I0006_CLSMAS.xml";

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener locationGroupsExtractorListener;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    private LocationGroupsMetaDataRepository locationGroupsMetaRepository;

    @Autowired
    private I0882Parser i0882Parser;

    @Autowired
    private LocationGroupsDataIntegrityProcessor locationGroupsDataIntegrityProcessor;

    @Autowired
    private DataIntegrityHandler dataIntegrityHandler;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private static KafkaTemplate<DataIntegrityResult, String> template;

    private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();

    private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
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
        dataIntegrityRepository.deleteAll();
    }

    @Test
    public void shouldMatchIntegrityResultsForMessageTypeClfmasFromKafka() throws InterruptedException {

        LocationGroupsMetaData locationGroupsMetaData = LocationGroupsMetaDataFactory.getClfmas01MetaData();
        locationGroupsMetaRepository.save(locationGroupsMetaData);

        addMessageToKafkaFromFile(FILE_NAME_SAMPLE);

        getDataIntegrityResultsList();

        assertLocationGroupsDataForClfmas();

        assertNumberOfRepositoryEntries(1);

    }

    @Test
    public void shouldMatchIntegrityResultsForMessageTypeClsmasFromKafka() throws InterruptedException {

        LocationGroupsMetaData locationGroupsMetaData = LocationGroupsMetaDataFactory.getClsmas03MetaData();
        locationGroupsMetaRepository.save(locationGroupsMetaData);

        addMessageToKafkaFromFile(CLSMAS_SAMPLE);

        getDataIntegrityResultsList();

        assertLocationGroupsDataForClsmas();

        assertNumberOfRepositoryEntries(1);

    }

    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithoutMdInterfaceFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_MDINTERFACE_MISSING);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);
    }

    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithoutMdHeaderFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_MDHEADER_MISSING);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);
    }

    @Test
    public void shouldMatchIntegrityResultsForMessageTypeClfmasMissingSite() throws InterruptedException {

        LocationGroupsMetaData locationGroupsMetaData = LocationGroupsMetaDataFactory.getClfmas03MetaDataMissingSite();
        locationGroupsMetaRepository.save(locationGroupsMetaData);
        addMessageToKafkaFromFile(FILE_NAME_SAMPLE);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(1);

        assertEquals(MISSING_SITEID_ERROR, dataIntegrityResults.get(0).getSapManifestError());

    }

    @Test
    public void shouldMatchIntegrityResultsForMessageTypeClsmasMissingClass() throws InterruptedException {

        LocationGroupsMetaData locationGroupsMetaData = LocationGroupsMetaDataFactory.getClsmas03MetaDataMissingClass();
        locationGroupsMetaRepository.save(locationGroupsMetaData);
        addMessageToKafkaFromFile(CLSMAS_SAMPLE);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(1);

        assertEquals(MISSING_CLASS_ERROR, dataIntegrityResults.get(0).getSapManifestError());

    }



    private void getDataIntegrityResultsList() {
        dataIntegrityResults = dataIntegrityRepository.findAll();
    }


    private void assertLocationGroupsDataForClfmas() {

        assertEquals(8, dataIntegrityResults.get(0).getIdocCount());
        assertEquals(7, dataIntegrityResults.get(0).getMissingIDOCsInES().size());
        assertEquals(3, dataIntegrityResults.get(0).getMissingSiteIdsInES().size());
        assertEquals(4, dataIntegrityResults.get(0).getSiteCount());

    }

    private void assertLocationGroupsDataForClsmas() {

        assertEquals(2, dataIntegrityResults.get(0).getIdocCount());
        assertEquals(1, dataIntegrityResults.get(0).getMissingIDOCsInES().size());
        assertEquals(1, dataIntegrityResults.get(0).getMissingGroupNameDescriptionInES().size());
        assertEquals(2, dataIntegrityResults.get(0).getClassCount());

    }

    private void assertNumberOfRepositoryEntries(final int expectedEntries) {
        assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
    }

    private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }


    private void putMessageOnKafka(final String message) throws InterruptedException {
        template.send(topic, message);
        locationGroupsExtractorListener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        locationGroupsExtractorListener.resetLatch();
    }


    private Set<String> getUniqueSourceTransactionIdsFromMessages() {
        final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
        return results.stream().map(DataIntegrityResult::getSourceTransactionId).collect(Collectors.toSet());
    }

}
