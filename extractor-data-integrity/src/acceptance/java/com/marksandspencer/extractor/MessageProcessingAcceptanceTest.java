package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.factory.LocationFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.helper.location.DataReconciliationHelper;
import com.marksandspencer.test.utils.extensions.services.containers.KafkaContainerExtension;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.utils.files.FileUtils;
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

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class MessageProcessingAcceptanceTest {

    private static final String FILE_NAME_LOCATION = "sample-location.xml";

    public static final String FILE_NAME_PRODUCT_MD_INTERFACE_MISSING = "sample-I0005-mdinterface-missing.xml";

    public static final String FILE_NAME_PRODUCT_DATE_RANGE_EXCEEDS_MAXIMUM = "sample-I0005-daterange-exceeds-maximum.xml";

    public static final String FILE_NAME_PRODUCT_INVALID_FRANCHISE_NAME = "sample-I0005-invalid-franchise.xml";

    private static final String FILE_NAME_PRODUCT = "sample-product.xml";

    private static final String DATA_INTEGRITY_ID = "0000001972329534";

    public static final Instant lastUpdated = DataReconciliationHelper.getInstantForDateTime("12.10.2018 08:36:03", "dd.MM.yyyy HH:mm:ss");

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Value("${scheduler.timezone}")
    private String timeZone;

    @Value("${scheduler.retentionPeriod}")
    private long retentionPeriod;

    @Value("${location.testProcessingTriesCount:}")
    private int giveUp;

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private Listener locationExtractor;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    private LocationRepository locationRepository;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @RegisterExtension
    public static final KafkaContainerExtension KAFKA_CONTAINER_EXTENSION = new KafkaContainerExtension();


    private List<DataIntegrityResult> dataIntegrityResults = new ArrayList<>();


    private DataIntegrityResult createDataIntegrityResultForScheduler() {
        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setSourceTransactionId(DATA_INTEGRITY_ID);
        dataIntegrityResult.setLastUpdated(lastUpdated);
        return dataIntegrityResult;
    }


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
        Location location = LocationFactory.buildExistingLocation();
        locationRepository.save(location);
    }

    @AfterEach
    public void tearDown() {
        final Set<String> ids = getUniqueSourceTransactionIdsFromMessages();

        for (String id : ids) {
            dataIntegrityRepository.deleteById(id);
        }
    }

    @Test
    public void shouldAddTwoDataIntegrityResultsForLocationFromKafka() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_LOCATION);


        getDataIntegrityResultsList();

        assertLocationData();

        assertNumberOfRepositoryEntries(1);

    }

    @Test
    public void shouldNotAddTwoDataIntegrityResultsForProductFromKafka() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRODUCT);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);

    }

    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithoutMdInterfaceFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_MD_INTERFACE_MISSING);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);
    }


    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithDateRangeExceedsMaximumFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_DATE_RANGE_EXCEEDS_MAXIMUM);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);
    }

    @Test
    public void shouldNotAddDataIntegrityResultsForMessageWithInvalidFranchiseNameFromKafkaMessage() throws InterruptedException {
        addMessageToKafkaFromFile(FILE_NAME_PRODUCT_INVALID_FRANCHISE_NAME);

        getDataIntegrityResultsList();

        assertNumberOfRepositoryEntries(0);
    }

    @Test
    public void testDataIntegrityScheduler() {
        dataIntegrityRepository.save(createDataIntegrityResultForScheduler());
        Instant purgeLimit = LocalDateTime.now(ZoneId.of(timeZone)).minusDays(retentionPeriod).toInstant(ZoneOffset.UTC);
        List<DataIntegrityResult> dataIntegrityResultsList = dataIntegrityRepository.findByLastUpdatedLessThan(purgeLimit);
        assertEquals(1, dataIntegrityResultsList.size());
    }

    private void getDataIntegrityResultsList() {
        int tries = 0;
        while (tries < giveUp) {
            if (dataIntegrityRepository.findAll().size() != 0) {
                dataIntegrityResults = dataIntegrityRepository.findAll();
            } else {
                try {
                    Thread.sleep(10000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                    Thread.currentThread().interrupt();
                }
            }
            tries++;
        }
    }


    private void assertLocationData() {
        assertEquals(1, dataIntegrityResults.get(0).getSapSiteCountInMongo());
        assertEquals(2, dataIntegrityResults.get(0).getSapSiteCountInSap());
        assertEquals(1, dataIntegrityResults.get(0).getLocationCountInMongo());
        assertEquals(2, dataIntegrityResults.get(0).getLocationCountInSap());
        assertEquals(0, dataIntegrityResults.get(0).getAdditionalSapSiteCountInMongo().size());
        assertEquals(0, dataIntegrityResults.get(0).getAdditionalLocationsInMongo().size());
        assertEquals(1, dataIntegrityResults.get(0).getAdditionalLocationsInSap().size());
        assertEquals(1, dataIntegrityResults.get(0).getAdditionalSapSiteCountInSap().size());
    }

    private void assertNumberOfRepositoryEntries(final int expectedEntries) {
        assertThat(dataIntegrityResults.size()).isEqualTo(expectedEntries);
    }

    private void addMessageToKafkaFromFile(final String fileName) throws InterruptedException {
        final String fileContents = FileUtils.readFile(fileName);
        putMessageOnKafka(fileContents);
    }


    private void putMessageOnKafka(final String message) throws InterruptedException {
        KAFKA_CONTAINER_EXTENSION.runProducer(topic, message);
        locationExtractor.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
        locationExtractor.resetLatch();
        Thread.sleep(4000);
    }


    private Set<String> getUniqueSourceTransactionIdsFromMessages() {
        final List<DataIntegrityResult> results = dataIntegrityRepository.findAll();
        return results.stream().map(DataIntegrityResult::getSourceTransactionId).collect(Collectors.toSet());
    }

}
