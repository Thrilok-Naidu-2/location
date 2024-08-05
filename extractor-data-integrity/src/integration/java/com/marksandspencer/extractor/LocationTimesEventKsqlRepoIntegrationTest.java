
package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvent;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.repository.DataIntegrityRepository;
import com.marksandspencer.extractor.repository.FilteredLocationEventRepository;
import com.marksandspencer.utils.files.FileUtils;
import io.confluent.ksql.api.client.Client;
import io.confluent.ksql.api.client.KsqlObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Disabled;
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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
@EmbeddedKafka(topics = {"${kafka.topic}"}, partitions = 1, brokerProperties = {"listeners=PLAINTEXT://localhost:9092", "port=9092"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
@Disabled
public class LocationTimesEventKsqlRepoIntegrationTest {

    @Value("${kafka.topic}")
    private String topic;

    @Value("${kafka.timeout}")
    private int kafkaTimeout;

    @Autowired
    private Listener listener;

    @Autowired
    private DataIntegrityRepository dataIntegrityRepository;

    @Autowired
    private FilteredLocationEventRepository filteredLocationEventRepository;

    @Autowired
    Client client;


    private KafkaTemplate<DataIntegrityResult, String> template;

    private List<DataIntegrityResult> dataIntegrityResults;

    private static final String FILE_NAME_LOCATION = "sample-I0005-times.xml";

    private static final String FILE_NAME_MISSING_LOCATION = "sample-I0005-timesMissing.xml";

    private static final String SAP_SITE_INVALID_GLN = "Found invalid GLN for the SapSiteCode";

    private static final String LOCATION_ID = "locationid";

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    private KafkaTemplate<DataIntegrityResult, String> buildKafkaTemplate() {
        Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
        ProducerFactory<DataIntegrityResult, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
        return new KafkaTemplate<>(pf);
    }

    @BeforeAll
    public void setUpData() throws ExecutionException, InterruptedException {

        List<KsqlObject> rows = Arrays.asList(
                new KsqlObject().put(LOCATION_ID, "5012068007704").put("id", "1"),
                new KsqlObject().put(LOCATION_ID, "5012068014771").put("id", "2"),
                new KsqlObject().put(LOCATION_ID, "5012068014795").put("id", "3"));
        insert(rows).join();
        Thread.sleep(5000);

        FilteredLocationEvent filteredLocationEvent = new FilteredLocationEvent();
        filteredLocationEvent.setFilteredReason(SAP_SITE_INVALID_GLN);
        filteredLocationEvent.setSapSiteCode("0036");
        filteredLocationEvent.setLastUpdated(Instant.now());
        filteredLocationEventRepository.save(filteredLocationEvent);

    }

    @BeforeEach
    public void setUp() {
        template = buildKafkaTemplate();
        template.setDefaultTopic(topic);
    }


    @Test
    public void shouldAddOneDataIntegrityResultsForProductFromKafkaMessageAndKsqlStream() throws InterruptedException {

        Thread.sleep(5000);
        addManifestMessageToKafkaFromFile(FILE_NAME_LOCATION);
        dataIntegrityResults = dataIntegrityRepository.findAll();
        assertEquals(0, dataIntegrityResults.get(0).getMissingLocationTimesEvents().size());

    }

    @Test
    public void shouldAddOneDataIntegrityResultsForMissingLocationEvent() throws InterruptedException {

        Thread.sleep(5000);
        addManifestMessageToKafkaFromFile(FILE_NAME_MISSING_LOCATION);
        dataIntegrityResults = dataIntegrityRepository.findAll();
        assertEquals(1, dataIntegrityResults.get(0).getMissingLocationTimesEvents().size());
        assertEquals("5012068013795", dataIntegrityResults.get(0).getMissingLocationTimesEvents().get(0));

    }

    private void addManifestMessageToKafkaFromFile(final String fileName) throws InterruptedException {

        String fileContents = FileUtils.readFile(fileName);
        Instant currenttime = Instant.now();
        Instant startTime = currenttime.minus(5, ChronoUnit.MINUTES);
        Instant endTime = currenttime.plus(5, ChronoUnit.MINUTES);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.ofOffset("UTC", ZoneOffset.UTC));
        fileContents = fileContents.replaceFirst("<STATIM>27.10.2022 06:55:00</STATIM>", "<STATIM>" + formatter.format(startTime) + "</STATIM>");
        fileContents = fileContents.replaceFirst("<ENDTIM>27.10.2022 08:00:00</ENDTIM>", "<ENDTIM>" + formatter.format(endTime) + "</ENDTIM>");
        Thread.sleep(2000);
        template.send(topic, fileContents);
        listener.getLatch().await(10000, TimeUnit.MILLISECONDS);
        listener.resetLatch();
    }

    private CompletableFuture<Void> insert(Collection<KsqlObject> rows) {
        return CompletableFuture.allOf(
                rows.stream()
                        .map(row -> client.insertInto("LOCATION_TIMES_FULL_DOC_EVENTS_STREAM", row))
                        .toArray(CompletableFuture[]::new)
        );
    }

    @AfterEach
    public void tearDownTestData() {
        dataIntegrityRepository.deleteAll();
        filteredLocationEventRepository.deleteById("1234");
    }
}
