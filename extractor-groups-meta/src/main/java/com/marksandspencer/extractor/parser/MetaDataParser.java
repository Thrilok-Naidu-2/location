package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;
import com.marksandspencer.extractor.repository.LocationGroupsMetaDataRepository;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.collections4.ListUtils;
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
import java.util.stream.IntStream;

import static java.util.Optional.ofNullable;

@Component
public class MetaDataParser {

    private CommonUtils commonUtils;

    private static final String CLSMAS_IDOC_TYPE = "CLSMAS03";

    private static final String CLFMAS_IDOC_TYPE = "CLFMAS01";

    @Autowired
    private LocationGroupsMetaDataRepository locationGroupsMetaDataRepository;

    public MetaDataParser(final CommonUtils commonUtils, final LocationGroupsMetaDataRepository locationGroupsMetaDataRepository) {
        this.commonUtils = commonUtils;
        this.locationGroupsMetaDataRepository = locationGroupsMetaDataRepository;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public List<LocationGroupsMetaData> parse(I0006Message i0006Message) {

        List<LocationGroupsMetaData> clsmas03MetaDataList = ofNullable(i0006Message.getPayload().getClsmas03())
                .map(value -> parse(i0006Message, value.getIdocList()))
                .orElseGet(Collections::emptyList);

        List<LocationGroupsMetaData> clfmas01MetaDataList = ofNullable(i0006Message.getPayload().getZmdeClfmas01Ext001())
                .map(value -> parse(i0006Message, value.getIdocList()))
                .orElseGet(Collections::emptyList);

        logger.debug("finished parsing I0006 message for metaData, ready for saving");

        return ListUtils.union(clsmas03MetaDataList, clfmas01MetaDataList);
    }

    private List<LocationGroupsMetaData> parse(final I0006Message i0006Message, final List<I0006Message.Idoc> idocList) {
        if (CollectionUtils.isEmpty(idocList)) {
            return Collections.EMPTY_LIST;
        }
        String messageId = retrieveMessageId(i0006Message.getHeader());
        String interfaceId = i0006Message.getHeader().getInterfaceId();
        String offSet = MDC.get("offSet");
        return idocList.stream()
                .map(idoc -> createLocationGroupsMetaData(idoc, offSet))
                .map(obj -> {
                    obj.setMessageId(messageId);
                    obj.setTopicName(interfaceId);
                    obj.setLastUpdatedSource(retrieveLastUpdatedSource(i0006Message.getHeader()));
                    return obj;
                }).collect(Collectors.toList());
    }

    private LocationGroupsMetaData createLocationGroupsMetaData(final I0006Message.Idoc idoc, String offSet) {
        return locationGroupsMetaDataRepository.findById(idoc.getEdiDc40().getDocNum())
                .map(metaData -> updateLocationGroupsMetaData(idoc, metaData, offSet))
                .orElseGet(() -> createNewLocationGroupsMetaData(idoc, offSet));
    }

    private LocationGroupsMetaData createNewLocationGroupsMetaData(final I0006Message.Idoc idoc, String offSet) {
        logger.debug("creating new metadata for IDoc : {}", idoc.getEdiDc40().getDocNum());
        LocationGroupsMetaData metaData = new LocationGroupsMetaData();
        metaData.setId(idoc.getEdiDc40().getDocNum());
        metaData.setMessageType(retrieveMessageType(idoc.getEdiDc40()));
        metaData.setiDocType(retrieveIdocType(idoc.getEdiDc40()));
        metaData.setOffSet(Collections.singletonList(offSet));
        if (CLFMAS_IDOC_TYPE.equals(idoc.getEdiDc40().getiDocType())) {
            metaData.setSiteId(parseSiteId(idoc));
        }
        if (CLSMAS_IDOC_TYPE.equals(idoc.getEdiDc40().getiDocType())) {
            metaData.setGroupNameDescription(parseGroupNameDescription(idoc));
        }
        metaData.setCreatedTimeStamp(retrieveCreatedTimeStamp(idoc.getEdiDc40().getCreatedTimeStamp()));
        logger.debug("Finished creating new metadata for IDoc : {}", idoc.getEdiDc40().getDocNum());
        return metaData;
    }

    private LocationGroupsMetaData updateLocationGroupsMetaData(final I0006Message.Idoc idoc, LocationGroupsMetaData metaData, String offSet) {
        logger.debug("updating metadata for IDoc : {}", idoc.getEdiDc40().getDocNum());
        List<String> offSetList = metaData.getOffSet();
        offSetList.add(offSet);
        metaData.setOffSet(offSetList);
        if (!idoc.getEdiDc40().getiDocType().equals(CLSMAS_IDOC_TYPE)) {
            metaData.setSiteId(parseSiteId(idoc, metaData));
        }
        if (idoc.getEdiDc40().getiDocType().equals(CLSMAS_IDOC_TYPE)) {
            metaData.setGroupNameDescription(parseGroupNameDescription(idoc, metaData.getGroupNameDescription()));
        }
        logger.debug("Finished updating metadata for IDoc : {}", idoc.getEdiDc40().getDocNum());
        return metaData;
    }

    private List<String> parseSiteId(final I0006Message.Idoc idoc) {
        return Collections.singletonList(idoc.getE10clfm().getObjek());
    }

    private List<String> parseSiteId(final I0006Message.Idoc idoc, LocationGroupsMetaData metaData) {
        List<String> siteList = metaData.getSiteId();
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
        IntStream.range(0, idoc.getE1klahm().getE1sworm().size())
                .filter(i -> isLangEnglish(idoc.getE1klahm().getE1sworm().get(i))).mapToObj(i -> concatGroupNameAndDescription(idoc.getE1klahm().getClazz(), idoc.getE1klahm().getE1sworm().get(i).getKschl()))
                .filter(g -> !descList.contains(g)).forEachOrdered(descList::add);
        return descList;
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
