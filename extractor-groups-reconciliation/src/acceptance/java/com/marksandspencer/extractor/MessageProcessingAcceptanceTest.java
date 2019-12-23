package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.LocationGroupsReconciliation;
import com.marksandspencer.extractor.factory.LocationGroupsReconciliationFactory;
import com.marksandspencer.extractor.kafka.Listener;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.repository.GroupsReconciliationRepository;
import com.marksandspencer.utils.files.FileUtils;
import org.json.simple.parser.ParseException;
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
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;


@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@EmbeddedKafka(topics = {"sample-topic"})
@TestPropertySource(properties = {"kafka.bootstrap-server=${spring.embedded.kafka.brokers}"})
@ActiveProfiles("test")
public class MessageProcessingAcceptanceTest {

	@Value("${kafka.topic}")
	private String topic;

	@Value("${kafka.timeout}")
	private int kafkaTimeout;

	@Resource
	private GroupsReconciliationRepository groupsReconciliationRepository;

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private Listener listener;

	@Autowired
	public EmbeddedKafkaBroker embeddedKafka;

	private static KafkaTemplate<LocationGroupsReconciliation, String> template;

	private static final String CLSMAS03_MESSAGE = "messages/I0006_CLSMAS_Message.xml";

	private static final String CLFMAS01_MESSAGE = "messages/I0006_CLFMAS_Message.xml";

	private static final String CLFMAS01_MESSAGE_UPDATED = "messages/I0006_CLFMAS_Message_Updated.xml";

	@BeforeAll
	public static void setUpBeforeClass() {
		System.setProperty("appender", "logstashConsoleAppender");
		System.setProperty("elasticSearchUrl", "");
	}

	@BeforeEach
	public void setUpKafka() throws Exception {
		final Map<String, Object> senderProps = KafkaTestUtils.producerProps(embeddedKafka);
		final DefaultKafkaProducerFactory<LocationGroupsReconciliation, String> pf = new DefaultKafkaProducerFactory<>(senderProps);
		template = new KafkaTemplate<>(pf);
	}

	@AfterEach
	public void tearDown() {
		groupsReconciliationRepository.deleteAll();
	}

	@Test
	public void testIfClsmas03IsReconciled() throws InterruptedException, ParseException {
		List<LocationGroupsReconciliation> expectedRecon = LocationGroupsReconciliationFactory.getClsmas03ReconciledList();
		addMessageFromFile(CLSMAS03_MESSAGE);
		List<LocationGroupsReconciliation> actualRecon = getProcessedReconciliationList();
		assertEquals(expectedRecon.get(0).getId(), actualRecon.get(0).getId());
		assertEquals(expectedRecon.get(1).getId(), actualRecon.get(1).getId());
	}

	@Test
	public void testIfClfmas01IsReconciled() throws InterruptedException, ParseException {
		List<LocationGroupsReconciliation> expectedRecon = LocationGroupsReconciliationFactory.getClfmas01ReconciledList();
		addMessageFromFile(CLFMAS01_MESSAGE);
		List<LocationGroupsReconciliation> actualRecon = getProcessedReconciliationList();
		assertEquals(expectedRecon.get(0).getId(), actualRecon.get(0).getId());
	}

	@Test
	public void testIfCountIsIncreasedForSplitMessages() throws InterruptedException, ParseException {
		List<LocationGroupsReconciliation> expectedRecon = LocationGroupsReconciliationFactory.getClfmas01ReconciledList();
		addMessageFromFile(CLFMAS01_MESSAGE);
		addMessageFromFile(CLFMAS01_MESSAGE);
		List<LocationGroupsReconciliation> actualRecon = getProcessedReconciliationList();
		assertEquals(expectedRecon.get(0).getId(), actualRecon.get(0).getId());
		assertEquals(expectedRecon.get(0).getCountOfSplitMessages(), actualRecon.get(0).getCountOfSplitMessages());
	}

	@Test
	public void testIfNewSiteIdIsAdded() throws InterruptedException, ParseException {
		List<LocationGroupsReconciliation> expectedRecon = LocationGroupsReconciliationFactory.getClfmas01ReconciledList();
		addMessageFromFile(CLFMAS01_MESSAGE);
		addMessageFromFile(CLFMAS01_MESSAGE_UPDATED);
		List<LocationGroupsReconciliation> actualRecon = getProcessedReconciliationList();
		assertEquals(expectedRecon.get(0).getId(), actualRecon.get(0).getId());
		assertEquals(expectedRecon.get(0).getCountOfSplitMessages(), actualRecon.get(0).getCountOfSplitMessages());
		assertEquals(expectedRecon.get(0).getSiteId().get(0), actualRecon.get(0).getSiteId().get(0));
		assertEquals(expectedRecon.get(0).getSiteId().get(1), actualRecon.get(0).getSiteId().get(1));
	}

	@Test
	public void testIfGroupNameDescriptionIsAddedForClsmas03() throws ParseException, InterruptedException {
		List<LocationGroupsReconciliation> expectedRecon = LocationGroupsReconciliationFactory.getClsmas03ReconciledList();
		addMessageFromFile(CLSMAS03_MESSAGE);
		List<LocationGroupsReconciliation> actualRecon = getProcessedReconciliationList();
		assertEquals(expectedRecon.get(0).getId(), actualRecon.get(0).getId());
		assertEquals(expectedRecon.get(0).getGroupNameDescription(), actualRecon.get(0).getGroupNameDescription());
		assertEquals(expectedRecon.get(1).getId(), actualRecon.get(1).getId());
		assertEquals(expectedRecon.get(1).getGroupNameDescription(), actualRecon.get(1).getGroupNameDescription());
	}

	private List<LocationGroupsReconciliation> getProcessedReconciliationList() {
		return groupsReconciliationRepository.findAll();
	}

	private void addMessageFromFile(final String fileName) throws InterruptedException, ParseException {
		final String fileContents = FileUtils.readFile(fileName);
		putMessageOnKafka(fileContents);
	}

	private void putMessageOnKafka(final String message) throws InterruptedException {
		template.send(topic, message);
		listener.getLatch().await(kafkaTimeout, TimeUnit.MILLISECONDS);
		listener.resetLatch();
	}
}
