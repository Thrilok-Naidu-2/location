package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.LocationGroupsReconciliation;
import com.marksandspencer.extractor.factory.LocationGroupsReconciliationFactory;
import com.marksandspencer.extractor.repository.GroupsReconciliationRepository;
import com.marksandspencer.helper.FileUtils;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
public class ReconciliationMessageParserTest {

	private static final String I006_CLSMAS03_MESSAGE = "messages/I0006_CLSMAS_Message.xml";

	private static final String I006_CLFMAS01_MESSAGE = "messages/I0006_CLFMAS_Message.xml";

	private ReconciliationMessageParser reconciliationMessageParser;

	private final GroupsReconciliationRepository groupsReconciliationRepository = mock(GroupsReconciliationRepository.class);

	@BeforeEach
	public void setUp() {
		reconciliationMessageParser = new ReconciliationMessageParser(new CommonUtils(), groupsReconciliationRepository);
	}

	private I0006Message buildI0006MessageObjectFromI006Xml(final String xmlfileName) {
		final String fileContent = FileUtils.readFile(xmlfileName);
		return (I0006Message) FileUtils.convertXmlStringToObject(fileContent, I0006Message.class);
	}

	@Test
	public void testReconciliationForClsmas03() {
		I0006Message message = buildI0006MessageObjectFromI006Xml(I006_CLSMAS03_MESSAGE);
		List<LocationGroupsReconciliation> actualRecon = reconciliationMessageParser.parse(message);
		List<LocationGroupsReconciliation> expectedRecon = LocationGroupsReconciliationFactory.getClsmas03ReconciledList();
		Assertions.assertEquals(expectedRecon.get(0).getId(), actualRecon.get(0).getId());
	}

	@Test
	public void testReconciliationForClfmas01() {
		I0006Message message = buildI0006MessageObjectFromI006Xml(I006_CLFMAS01_MESSAGE);
		List<LocationGroupsReconciliation> actualRecon = reconciliationMessageParser.parse(message);
		List<LocationGroupsReconciliation> expectedRecon = LocationGroupsReconciliationFactory.getClfmas01ReconciledList();
		Assertions.assertEquals(expectedRecon.get(0).getId(), actualRecon.get(0).getId());
	}

	@Test
	public void testIfGroupNameDescriptionIsSetForClsmas03() {
		I0006Message message = buildI0006MessageObjectFromI006Xml(I006_CLSMAS03_MESSAGE);
		List<LocationGroupsReconciliation> actualRecon = reconciliationMessageParser.parse(message);
		List<LocationGroupsReconciliation> expectedRecon = LocationGroupsReconciliationFactory.getClsmas03ReconciledList();
		Assertions.assertEquals(expectedRecon.get(0).getId(), actualRecon.get(0).getId());
		Assertions.assertEquals(expectedRecon.get(0).getGroupNameDescription(), actualRecon.get(0).getGroupNameDescription());
	}

	@Test
	public void testIfSiteIdIsSetForClfmas01() {
		I0006Message message = buildI0006MessageObjectFromI006Xml(I006_CLFMAS01_MESSAGE);
		List<LocationGroupsReconciliation> actualRecon = reconciliationMessageParser.parse(message);
		List<LocationGroupsReconciliation> expectedRecon = LocationGroupsReconciliationFactory.getClfmas01ReconciledList();
		Assertions.assertEquals(expectedRecon.get(0).getId(), actualRecon.get(0).getId());
		Assertions.assertEquals(expectedRecon.get(0).getSiteId(), actualRecon.get(0).getSiteId());
	}

}
