package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.LocationGroupsReconciliation;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.collections.ListUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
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

	public ReconciliationMessageParser(final CommonUtils commonUtils) {
		this.commonUtils = commonUtils;
	}

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public List<LocationGroupsReconciliation> parse(I0006Message i0006Message) {

		List<LocationGroupsReconciliation> clmas03ReconList = ofNullable(i0006Message.getPayload().getClsmas03())
				.map(value -> parse(i0006Message, value.getIdocList()))
				.orElseGet(Collections::emptyList);

		List<LocationGroupsReconciliation> clfmas01Ext001ReconList = ofNullable(i0006Message.getPayload().getZmdeClfmas01Ext001())
				.map(value -> parse(i0006Message, value.getIdocList()))
				.orElseGet(Collections::emptyList);

		logger.info("finished parsing I0006 message for reconciliation");

		return ListUtils.union(clmas03ReconList, clfmas01Ext001ReconList);
	}

	private List<LocationGroupsReconciliation> parse(final I0006Message i0006Message, final List<I0006Message.Idoc> idocList) {
		if (CollectionUtils.isEmpty(idocList)) {
			return Collections.EMPTY_LIST;
		}
		String messageId = retrieveMessageId(i0006Message.getHeader());
		String offSet = MDC.get("offSet");

		String interfaceId = i0006Message.getHeader().getInterfaceId();
		List<LocationGroupsReconciliation> reconciliationList = idocList.stream()
				.map(this::createLocationGroupsReconciliation)
				.map(obj -> {
					obj.setMessageId(messageId);
					obj.setTopicName(interfaceId);
					obj.setOffSet(offSet);
					return obj;
				}).collect(Collectors.toList());
		return reconciliationList;
	}

	private LocationGroupsReconciliation createLocationGroupsReconciliation(final I0006Message.Idoc idoc) {
		LocationGroupsReconciliation locationGroupsReconciliation = new LocationGroupsReconciliation();
		locationGroupsReconciliation.setId(idoc.getEdiDc40().getDocNum());
		locationGroupsReconciliation.setMessageType(retrieveMessageType(idoc.getEdiDc40()));
		locationGroupsReconciliation.setiDocType(retrieveIdocType(idoc.getEdiDc40()));
		locationGroupsReconciliation.setCreatedTimeStamp(retrieveCreatedTimeStamp(idoc.getEdiDc40().getCreatedTimeStamp()));
		return locationGroupsReconciliation;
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
		Instant instant = localDateTime.toInstant(ZoneOffset.UTC);
		return instant;
	}

}
