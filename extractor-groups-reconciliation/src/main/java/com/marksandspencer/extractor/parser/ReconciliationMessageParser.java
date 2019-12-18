package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.LocationGroupsReconciliation;
import com.marksandspencer.extractor.repository.GroupsReconciliationRepository;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.collections.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Optional.ofNullable;

@Component
public class ReconciliationMessageParser {

	private CommonUtils commonUtils;

	@Autowired
	private GroupsReconciliationRepository groupsReconciliationRepository;

	public ReconciliationMessageParser(final CommonUtils commonUtils, final GroupsReconciliationRepository groupsReconciliationRepository) {
		this.commonUtils = commonUtils;
		this.groupsReconciliationRepository = groupsReconciliationRepository;
	}

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public List parse(I0006Message i0006Message) {

		List<LocationGroupsReconciliation> clmas03ReconList = ofNullable(i0006Message.getPayload().getClsmas03())
				.map(value -> parse(i0006Message, value.getIdocList()))
				.orElseGet(Collections::emptyList);

		List<LocationGroupsReconciliation> clfmas01Ext001ReconList = ofNullable(i0006Message.getPayload().getZmdeClfmas01Ext001())
				.map(value -> parse(i0006Message, value.getIdocList()))
				.orElseGet(Collections::emptyList);

		logger.info("finished parsing I0006 message for reconciliation");

		return ListUtils.union(clmas03ReconList, clfmas01Ext001ReconList);
	}

	private List parse(final I0006Message i0006Message, final List<I0006Message.Idoc> idocList) {
		if (CollectionUtils.isEmpty(idocList)) {
			return Collections.EMPTY_LIST;
		}
		String messageId = retrieveMessageId(i0006Message.getHeader());
		String offSet = MDC.get("offSet");

		String interfaceId = i0006Message.getHeader().getInterfaceId();
		return idocList.stream()
				.map(this::createLocationGroupsReconciliation)
				.map(obj -> {
					obj.setMessageId(messageId);
					obj.setTopicName(interfaceId);
					obj.setOffSet(offSet);
					return obj;
				}).collect(Collectors.toList());
	}

	private LocationGroupsReconciliation createLocationGroupsReconciliation(final I0006Message.Idoc idoc) {
		LocationGroupsReconciliation locationGroupsReconciliation;
		if (groupsReconciliationRepository.existsById(idoc.getEdiDc40().getDocNum())) {
			locationGroupsReconciliation = reconcileExistingLocationGroups(idoc);
			return locationGroupsReconciliation;
		} else {
			locationGroupsReconciliation = new LocationGroupsReconciliation();
			locationGroupsReconciliation.setId(idoc.getEdiDc40().getDocNum());
			locationGroupsReconciliation.setMessageType(retrieveMessageType(idoc.getEdiDc40()));
			locationGroupsReconciliation.setiDocType(retrieveIdocType(idoc.getEdiDc40()));
			locationGroupsReconciliation.setCountOfSplitMessages(1);
			locationGroupsReconciliation.setSiteId(parseSiteId(idoc));
			locationGroupsReconciliation.setCreatedTimeStamp(retrieveCreatedTimeStamp(idoc.getEdiDc40().getCreatedTimeStamp()));
			return locationGroupsReconciliation;
		}

	}

	private LocationGroupsReconciliation reconcileExistingLocationGroups(final I0006Message.Idoc idoc) {
		LocationGroupsReconciliation locationGroupsReconciliation = groupsReconciliationRepository.findById(idoc.getEdiDc40().getDocNum()).get();
		int count = locationGroupsReconciliation.getCountOfSplitMessages();
		if (idoc.getEdiDc40().getiDocType().equals("CLSMAS03")) {
			locationGroupsReconciliation.setCountOfSplitMessages(count + 1);
			return locationGroupsReconciliation;
		} else {
			locationGroupsReconciliation.setCountOfSplitMessages(count + 1);
			locationGroupsReconciliation.setSiteId(parseSiteId(idoc, locationGroupsReconciliation));
			return locationGroupsReconciliation;
		}
	}

	private List<String> parseSiteId(final I0006Message.Idoc idoc) {
		List<String> siteList = new ArrayList<>();
		if (!idoc.getEdiDc40().getiDocType().equals("CLSMAS03")) {
			String siteId = idoc.getE10clfm().getObjek();
			siteList.add(siteId);
		}
		return siteList;
	}

	private List<String> parseSiteId(final I0006Message.Idoc idoc, LocationGroupsReconciliation locationGroupsReconciliation) {
		List<String> siteList = locationGroupsReconciliation.getSiteId();
		if (!siteList.contains(idoc.getE10clfm().getObjek())) {
			siteList.add(idoc.getE10clfm().getObjek());
		}
		return siteList;
	}

	private String retrieveMessageType(I0006Message.EdiDc40 ediDc40) {
		return ediDc40.getMessageType();
	}

	private String retrieveIdocType(I0006Message.EdiDc40 ediDc40) {
		return ediDc40.getiDocType();
	}

	private String retrieveMessageId(final I0006Message.Header header) {
		String messageId = header != null ? header.getMessageId() : null;
		return (String) commonUtils.requiredFieldConversion(messageId, "messageId");
	}

	private Instant retrieveCreatedTimeStamp(String timeStamp) {
		LocalDateTime localDateTime = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").parse(timeStamp, LocalDateTime::from);
		return localDateTime.toInstant(ZoneOffset.UTC);
	}

}
