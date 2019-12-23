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
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Optional.ofNullable;

@Component
public class ReconciliationMessageParser {

	private CommonUtils commonUtils;

	private static final String CLSMAS_IDOC_TYPE = "CLSMAS03";

	private static final String CLFMAS_IDOC_TYPE = "CLFMAS01";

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
					obj.setLastUpdatedSource(retrieveLastUpdatedSource(i0006Message.getHeader()));
					return obj;
				}).collect(Collectors.toList());
	}

	private LocationGroupsReconciliation createLocationGroupsReconciliation(final I0006Message.Idoc idoc) {
		return groupsReconciliationRepository.findById(idoc.getEdiDc40().getDocNum())
				.map(reconciliation -> updateLocationGroupsReconciliation(idoc, reconciliation))
				.orElseGet(() -> createNewLocationGroupsReconciliation(idoc));
	}

	private LocationGroupsReconciliation createNewLocationGroupsReconciliation(final I0006Message.Idoc idoc) {
		LocationGroupsReconciliation reconciliation = new LocationGroupsReconciliation();
		reconciliation.setId(idoc.getEdiDc40().getDocNum());
		reconciliation.setMessageType(retrieveMessageType(idoc.getEdiDc40()));
		reconciliation.setiDocType(retrieveIdocType(idoc.getEdiDc40()));
		reconciliation.setCountOfSplitMessages(1);
		if (CLFMAS_IDOC_TYPE.equals(idoc.getEdiDc40().getiDocType())) {
			reconciliation.setSiteId(parseSiteId(idoc));
		}
		if (CLSMAS_IDOC_TYPE.equals(idoc.getEdiDc40().getiDocType())) {
			reconciliation.setGroupNameDescription(parseGroupNameDescription(idoc));
		}
		reconciliation.setCreatedTimeStamp(retrieveCreatedTimeStamp(idoc.getEdiDc40().getCreatedTimeStamp()));
		return reconciliation;
	}

	private LocationGroupsReconciliation updateLocationGroupsReconciliation(final I0006Message.Idoc idoc, LocationGroupsReconciliation reconciliation) {
		reconciliation.setCountOfSplitMessages(reconciliation.getCountOfSplitMessages() + 1);
		if (!idoc.getEdiDc40().getiDocType().equals(CLSMAS_IDOC_TYPE)) {
			reconciliation.setSiteId(parseSiteId(idoc, reconciliation));
		}
		if (idoc.getEdiDc40().getiDocType().equals(CLSMAS_IDOC_TYPE)) {
			reconciliation.setGroupNameDescription(parseGroupNameDescription(idoc, reconciliation.getGroupNameDescription()));
		}
		return reconciliation;
	}

	private List<String> parseSiteId(final I0006Message.Idoc idoc) {
		return Collections.singletonList(idoc.getE10clfm().getObjek());
	}

	private List<String> parseSiteId(final I0006Message.Idoc idoc, LocationGroupsReconciliation reconciliation) {
		List<String> siteList = reconciliation.getSiteId();
		if (!siteList.contains(idoc.getE10clfm().getObjek())) {
			siteList.add(idoc.getE10clfm().getObjek());
		}
		return siteList;
	}

	private List<String> parseGroupNameDescription(final I0006Message.Idoc idoc) {
		return idoc.getE1klahm().getE1sworm().stream()
				.filter(this::isLangEnglish)
				.map(e1sworm -> concatGroupNameAndDescription(idoc.getE1klahm().getClazz(), e1sworm.getKschl()))
				.collect(Collectors.toList());
	}

	private List<String> parseGroupNameDescription(final I0006Message.Idoc idoc, List<String> descList) {
		return idoc.getE1klahm().getE1sworm().stream()
				.filter(this::isLangEnglish)
				.map(e1sworm -> concatGroupNameAndDescription(idoc.getE1klahm().getClazz(), e1sworm.getKschl()))
				.filter(s -> !descList.contains(s))
				.collect(Collectors.toList());
	}

	private boolean isLangEnglish(final I0006Message.E1sworm e1sworm) {
		return "01".equals(e1sworm.getKlpos()) && "EN".equals(e1sworm.getSprasIso());
	}

	private String concatGroupNameAndDescription(String clazz, String desc) {
		return clazz + "-" + desc;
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

	private Instant retrieveLastUpdatedSource(I0006Message.Header header) {
		String createdAt = header != null ? header.getCreatedAt() : null;
		return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedTimestamp", Instant.class);
	}

}
