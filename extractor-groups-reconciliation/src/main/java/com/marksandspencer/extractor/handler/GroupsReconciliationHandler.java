package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.LocationGroupsReconciliation;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.parser.ReconciliationMessageParser;
import com.marksandspencer.extractor.repository.GroupsReconciliationRepository;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GroupsReconciliationHandler {

	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private ReconciliationMessageParser reconciliationMessageParser;

	@Autowired
	private GroupsReconciliationRepository groupsReconciliationRepository;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	private CommonUtils commonUtils;


	public void process(final ConsumerRecord<?, ?> record) {
		try {
			System.out.println("Entering GroupsReconciliationHandler.process ");
			I0006Message i0006Message = kafkaMessageParser.unmarshalI0006Message(record);
			process(i0006Message);
		} catch (Exception e) {
			logger.error("Processing message failed.", e);
		} finally {
			MDC.clear();
		}
	}

	private void process(final I0006Message message) {
		logWithMessageId(message);
		logger.info("Processing message.");
		List<LocationGroupsReconciliation> reconciliationList = reconciliationMessageParser.parse(message);
		saveLocationGroupsReconciliation(reconciliationList);
	}

	private void logWithMessageId(final I0006Message i0006Message) {
		if (i0006Message != null && i0006Message.getHeader() != null) {
			String messageId = i0006Message.getHeader().getMessageId();
			MDC.put("messageId", messageId);
		} else {
			logger.warn("No Message ID found for message");
		}
	}

	protected void saveLocationGroupsReconciliation(final List<LocationGroupsReconciliation> reconciliationList) {
		try {
			groupsReconciliationRepository.saveAll(reconciliationList);
			logger.info("reconciliation is saved");
		} catch (Exception e) {
			logger.error("reconciliation could not be saved", e);
		}
	}

	public GroupsReconciliationRepository getGroupsReconciliationRepository() {
		return groupsReconciliationRepository;
	}

	public void setGroupsReconciliationRepository(final GroupsReconciliationRepository groupsReconciliationRepository) {
		this.groupsReconciliationRepository = groupsReconciliationRepository;
	}
}
