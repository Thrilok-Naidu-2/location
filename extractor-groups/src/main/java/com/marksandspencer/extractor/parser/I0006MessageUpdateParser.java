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
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


@Component
public class I0006MessageUpdateParser {

    private static final String[] CREATE_UPDATE_FLAGS = {"004", "005", "009"};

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
        List<I0006Message.Idoc> consolidatedIdocList = new ArrayList<>();
        if (clsmas03 != null && CollectionUtils.isNotEmpty(clsmas03.getIdocList())) {
            consolidatedIdocList.addAll(clsmas03.getIdocList());
        }
        if (zmdeClfmas01Ext001 != null && CollectionUtils.isNotEmpty(zmdeClfmas01Ext001.getIdocList())) {
            consolidatedIdocList.addAll(zmdeClfmas01Ext001.getIdocList());
        }
        final I0006Message.Header header = i0006Message.getHeader();
        final UpdateParseResultsWrapper wrapper = new UpdateParseResultsWrapper();
        consolidatedIdocList.stream()
                .filter(i0006MessageValidator::isValidLocationGroupOrIdoc).filter(this::isLocationGroupToCreateOrUpdate)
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
                wrapper.getLocationGroupList().add(getLocationGroup(e1klahm, header, idoc, parentGroupType));
            }
            if (e10clfm != null && CollectionUtils.isNotEmpty(e10clfm.getE1ksskmList())) { // insert/update of Location's groups
                int sapSiteCodeLength = StringUtils.length(e10clfm.getObjek());
                if (sapSiteCodeLength < 4) {
                    return;
                }
                updateGlnLocationGroupsList(e10clfm, wrapper, header, idoc);
            }
        } else {
            LoggingConstants.logRequiredAttributeMsg("e1klahm");
            LoggingConstants.logRequiredAttributeMsg("e1oclfm");
        }
    }

    private void updateGlnLocationGroupsList(I0006Message.E10clfm e10clfm, UpdateParseResultsWrapper wrapper, I0006Message.Header header, I0006Message.Idoc idoc) {
        GlnToSapSiteCodeCache cacheEntry = getCachEntry(e10clfm);
        if (cacheEntry != null) {
            String locationId = cacheEntry.getId();
            List<GlnLocationGroups.ParentGroup> parentGroupList = getParentGroupList(e10clfm);
            if (!parentGroupList.isEmpty()) {
                wrapper.getGlnLocationGroupsList().add(getGlnLocationGroups(header, idoc, locationId, parentGroupList));
            }
        }
    }

    private List<GlnLocationGroups.ParentGroup> getParentGroupList(I0006Message.E10clfm e10clfm) {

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
                    parentGroup.setGroups(new ArrayList<>());
                    parentGroupList.add(parentGroup);
                }
                GlnLocationGroups.ParentGroup.Group group = new GlnLocationGroups.ParentGroup.Group();
                group.setGroupId((String) this.commonUtils.requiredFieldConversion(e1ksskm.getClazz(), "groupId"));
                parentGroup.getGroups().add(group);
            } else {
                LoggingConstants.logRequiredAttributeMsg("locationGroup");
            }
        }
        return parentGroupList;
    }

    private GlnLocationGroups getGlnLocationGroups(I0006Message.Header header, I0006Message.Idoc idoc, String locationId, List<GlnLocationGroups.ParentGroup> parentGroupList) {

        GlnLocationGroups glnLocationGroups = new GlnLocationGroups();
        glnLocationGroups.setMessageId(retrieveMessageId(header));
        glnLocationGroups.setOffsets(new ArrayList<>());
        glnLocationGroups.getOffsets().add(MDC.get(LocationGroupsExtractor.OFFSET));
        glnLocationGroups.setIdocNumber(retrieveIdocNumber(idoc));
        glnLocationGroups.setLastUpdatedSource(retrieveMessageTimestamp(header));
        glnLocationGroups.setId((String) this.commonUtils.requiredFieldConversion(locationId, "id"));
        glnLocationGroups.setParentGroups(parentGroupList);

        return glnLocationGroups;
    }

    private GlnToSapSiteCodeCache getCachEntry(I0006Message.E10clfm e10clfm) {
        return cacheLoader.getGlnToSapSiteCodeCacheList().stream()
                .filter(glnToSapSiteCode -> glnToSapSiteCode.getValue().equals(StringUtils.substring(e10clfm.getObjek(), -4))).findFirst().orElse(null);
    }

    private LocationGroup getLocationGroup(I0006Message.E1klahm e1klahm, I0006Message.Header header, I0006Message.Idoc idoc, ParentGroupType parentGroupType) {

        LocationGroup locationGroup = new LocationGroup();
        locationGroup.setLocationGroupId((String) this.commonUtils.requiredFieldConversion(e1klahm.getClazz(), "groupId"));
        locationGroup.setMessageId(retrieveMessageId(header));
        locationGroup.setOffset(MDC.get(LocationGroupsExtractor.OFFSET));
        locationGroup.setIdocNumber(retrieveIdocNumber(idoc));
        locationGroup.setLastUpdatedSource(retrieveMessageTimestamp(header));
        locationGroup.setParentGroupId(parentGroupType);
        if (CollectionUtils.isNotEmpty(e1klahm.getE1sworm())) {
            locationGroup.setGroupName((String) this.commonUtils.requiredFieldConversion(getGroupName(e1klahm), "name"));
        } else {
            locationGroup.setGroupName(LoggingConstants.STRING_NOT_DEFINED);
            LoggingConstants.logRequiredAttributeMsg("groupName");
        }

        return locationGroup;
    }

    private String getGroupName(I0006Message.E1klahm e1klahm) {
        String groupName = "";
        Optional<I0006Message.E1sworm> e1swormOptional = e1klahm.getE1sworm().stream()
                .filter(e1sworm -> StringUtils.equals(e1sworm.getSprasIso(), "EN")
                        && StringUtils.equals(e1sworm.getKlpos(), "01")).findFirst();
        if (e1swormOptional.isPresent()) {
            groupName = e1swormOptional.get().getKschl();
        }
        return groupName;
    }

    private Instant retrieveMessageTimestamp(I0006Message.Header header) {
        String createdAt = header != null ? header.getCreatedAt() : null;
        return (Instant) commonUtils.requiredFieldConversion(createdAt, "CreatedTimestamp", Instant.class);
    }

    private String retrieveMessageId(final I0006Message.Header header) {
        String messageId = header != null ? header.getMessageId() : null;
        return (String) commonUtils.requiredFieldConversion(messageId, "MessageId");
    }

    private String retrieveIdocNumber(final I0006Message.Idoc idoc) {
        String idocNumber = idoc.getEdiDc40() != null ? idoc.getEdiDc40().getDocNum() : null;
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
