package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.GlnLocationGroups;
import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.domain.common.ParentGroupType;
import com.marksandspencer.extractor.domain.wrappers.UpdateParseResultsWrapper;
import com.marksandspencer.extractor.kafka.LocationGroupsExtractor;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;



@Component
public class I0006MessageUpdateParser {

    private static final String[] CREATE_UPDATE_FLAGS = {"004", "005", "009"};

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final CommonUtils commonUtils;

    private final I0006MessageValidator i0006MessageValidator;


    @Autowired
    private CacheLoader cacheLoader;

    public I0006MessageUpdateParser(I0006MessageValidator i0006MessageValidator, CommonUtils commonUtils) {
        this.i0006MessageValidator = i0006MessageValidator;
        this.commonUtils = commonUtils;

    }

    public UpdateParseResultsWrapper parse(final I0006Message i0006Message) {
        i0006MessageValidator.validateMessage(i0006Message);
        I0006Message.Payload payload = i0006Message.getPayload();
        I0006Message.Clsmas03 clsmas03 = payload.getClsmas03();
        I0006Message.ZmdeClfmas01Ext001 zmdeClfmas01Ext001 = payload.getZmdeClfmas01Ext001();
        List<I0006Message.Idoc> consolidatedIdocList = new ArrayList();
        if (clsmas03 != null && CollectionUtils.isNotEmpty(clsmas03.getIdocList())) {
            consolidatedIdocList.addAll(clsmas03.getIdocList());
        }
        if (zmdeClfmas01Ext001 != null && CollectionUtils.isNotEmpty(zmdeClfmas01Ext001.getIdocList())) {
            consolidatedIdocList.addAll(zmdeClfmas01Ext001.getIdocList());
        }
        final I0006Message.Header header = i0006Message.getHeader();
        final UpdateParseResultsWrapper wrapper = new UpdateParseResultsWrapper();
        consolidatedIdocList.stream()
                .filter(i0006MessageValidator::isValidLocationGroup).filter(this::isLocationGroupToCreateOrUpdate)
                .forEach(idoc -> collectParseResultsToWrapper(header, idoc, wrapper));
        return wrapper;
    }

    private void collectParseResultsToWrapper(I0006Message.Header header, I0006Message.Idoc idoc, UpdateParseResultsWrapper wrapper) {
        I0006Message.E1klahm e1klahm = idoc.getE1klahm();
        I0006Message.E10clfm e10clfm = idoc.getE10clfm();
        if (e1klahm != null || e10clfm != null) {  // insert/update of Location group
            if (e1klahm != null) {
                String parentGroupId = (String) this.commonUtils.requiredFieldConversion(e1klahm.getKlagr(), "parentGroupId");
                ParentGroupType parentGroupType;
                try {
                    parentGroupType = ParentGroupType.valueOf(parentGroupId);
                } catch (IllegalArgumentException iae) {
                    return;
                }
                LocationGroup locationGroup = new LocationGroup();
                locationGroup.setLocationGroupId((String) this.commonUtils.requiredFieldConversion(e1klahm.getClazz(), "groupId"));
                locationGroup.setMessageId(retrieveMessageId(header));
                locationGroup.setOffset(MDC.get(LocationGroupsExtractor.MDC_KEY_OFFSET));
                locationGroup.setIdocNumber(retrieveIdocNumber(idoc));
                locationGroup.setLastUpdatedSource(retrieveMessageTimestamp(header));
                locationGroup.setParentGroupId(parentGroupType);
                if (CollectionUtils.isNotEmpty(e1klahm.getE1sworm())) {
                    String groupName = e1klahm.getE1sworm().stream()
                            .filter(e1sworm -> StringUtils.equals(e1sworm.getSprasIso(), "EN")
                                    && StringUtils.equals(e1sworm.getKlpos(), "01")).findFirst().get().getKschl();
                    locationGroup.setGroupName((String) this.commonUtils.requiredFieldConversion(groupName, "name"));
                } else {
                    locationGroup.setGroupName(LoggingConstants.STRING_NOT_DEFINED);
                    LoggingConstants.logRequiredAttributeMsg("groupName");
                }
                wrapper.getLocationGroupList().add(locationGroup);
            }
            if (e10clfm != null && CollectionUtils.isNotEmpty(e10clfm.getE1ksskmList())) { // insert/update of Location's groups
                int sapSiteCodeLength = StringUtils.length(e10clfm.getObjek());
                if (sapSiteCodeLength < 4) {
                    return;
                }
                final String sapSiteCode = StringUtils.substring(e10clfm.getObjek(),  - 4);
                GlnToSapSiteCodeCache cacheEntry = cacheLoader.getGlnToSapSiteCodeCacheList().stream()
                        .filter(glnToSapSiteCode -> glnToSapSiteCode.getValue().equals(sapSiteCode)).findFirst().orElse(null);
                if (cacheEntry == null) {
                    return;
                } else {
                    String locationId = cacheEntry.getId();
                    List<GlnLocationGroups.ParentGroup> parentGroupList = new ArrayList<>(e10clfm.getE1ksskmList().size());
                    for (I0006Message.E1ksskm e1ksskm : e10clfm.getE1ksskmList()) {
                        if (e1ksskm.getZ1mdE1ksskm001() != null) {
                            GlnLocationGroups.ParentGroup parentGroup = parentGroupList.stream()
                                    .filter(currentParentGroup -> (e1ksskm.getZ1mdE1ksskm001().getKlagr().equals(currentParentGroup.getParentGroupId().name())))
                                    .findFirst().orElse(null);
                            if (parentGroup == null) {
                                parentGroup = new GlnLocationGroups.ParentGroup();
                                String parentGroupId = (String) this.commonUtils.requiredFieldConversion(e1ksskm.getZ1mdE1ksskm001().getKlagr(), "parentGroupId");
                                try {
                                    parentGroup.setParentGroupId(ParentGroupType.valueOf(parentGroupId));
                                } catch (IllegalArgumentException iae) {
                                    continue;
                                }
                                parentGroup.setGroups(new ArrayList());
                                parentGroupList.add(parentGroup);
                            }
                            GlnLocationGroups.ParentGroup.Group group = new GlnLocationGroups.ParentGroup.Group();
                            group.setGroupId((String) this.commonUtils.requiredFieldConversion(e1ksskm.getClazz(), "groupId"));
                            parentGroup.getGroups().add(group);
                        } else {
                            LoggingConstants.logRequiredAttributeMsg("locationGroup");
                        }
                    }
                    if (!parentGroupList.isEmpty()) {
                        GlnLocationGroups glnLocationGroups = new GlnLocationGroups();
                        glnLocationGroups.setMessageId(retrieveMessageId(header));
                        glnLocationGroups.setOffsets(new ArrayList<>());
                        glnLocationGroups.getOffsets().add(MDC.get(LocationGroupsExtractor.MDC_KEY_OFFSET));
                        glnLocationGroups.setIdocNumber(retrieveIdocNumber(idoc));
                        glnLocationGroups.setLastUpdatedSource(retrieveMessageTimestamp(header));
                        glnLocationGroups.setId((String) this.commonUtils.requiredFieldConversion(locationId, "id"));
                        glnLocationGroups.setParentGroups(parentGroupList);
                        wrapper.getGlnLocationGroupsList().add(glnLocationGroups);
                    }
                }
            }
        } else {
            LoggingConstants.logRequiredAttributeMsg("e1klahm");
            LoggingConstants.logRequiredAttributeMsg("e1oclfm");
        }
    }

    private Instant retrieveMessageTimestamp(I0006Message.Header header) {
        String createdAt = header != null ? header.getCreatedAt() : null;
        return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedTimestamp", Instant.class);
    }

    private String retrieveMessageId(final I0006Message.Header header) {
        String messageId =  header != null ? header.getMessageId() : null;
        return (String) commonUtils.requiredFieldConversion(messageId, "MessageId");
    }

    private String retrieveIdocNumber(final I0006Message.Idoc idoc) {
        String idocNumber =  idoc.getEdiDc40() != null ? idoc.getEdiDc40().getDocNum() : null;
        return (String) commonUtils.requiredFieldConversion(idocNumber, "IdocNumber");
    }

    private boolean isLocationGroupToCreateOrUpdate(final I0006Message.Idoc idoc) {
        boolean isE1klahmToCreateOrUpdate = false;
        boolean isE1oclfmToCreateOrUpdate = false;
        I0006Message.E1klahm e1klahm = idoc.getE1klahm();
        I0006Message.E10clfm e1oclfm = idoc.getE10clfm();
        if (e1klahm != null && ArrayUtils.contains(CREATE_UPDATE_FLAGS, e1klahm.getMsgfn())) {
            isE1klahmToCreateOrUpdate = true;
        }
        if (e1oclfm != null && ArrayUtils.contains(CREATE_UPDATE_FLAGS, e1oclfm.getMsgfn())) {
            isE1oclfmToCreateOrUpdate = true;
        }
        return (isE1klahmToCreateOrUpdate || isE1oclfmToCreateOrUpdate);
    }
}
