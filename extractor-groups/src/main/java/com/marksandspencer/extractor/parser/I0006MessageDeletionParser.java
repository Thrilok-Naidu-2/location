package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.GlnLocationGroups;
import com.marksandspencer.extractor.domain.common.ParentGroupType;
import com.marksandspencer.extractor.domain.wrappers.DeleteParseResultsWrapper;
import com.marksandspencer.utils.logging.LoggingConstants;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import com.marksandspencer.utils.xstream.CommonUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;


@Component
public class I0006MessageDeletionParser {

    private static final String DELETE_FLAG = "003";

    Logger logger = LoggerFactory.getLogger(getClass());

    private I0006MessageValidator i0006MessageValidator;

    private CommonUtils commonUtils;

    @Autowired
    private CacheLoader cacheLoader;

    @Autowired
    public I0006MessageDeletionParser(I0006MessageValidator i0006MessageValidator, CommonUtils commonUtils) {
        this.i0006MessageValidator = i0006MessageValidator;
        this.commonUtils = commonUtils;
    }

    public DeleteParseResultsWrapper parse(I0006Message i0006Message) {
        i0006MessageValidator.validateMessage(i0006Message);
        I0006Message.Clsmas03 clsmas03 = i0006Message.getPayload().getClsmas03();
        I0006Message.ZmdeClfmas01Ext001 zmdeClfmas01Ext001 = i0006Message.getPayload().getZmdeClfmas01Ext001();
        List<I0006Message.Idoc> consolidatedIdocList = new ArrayList<>();
        if (clsmas03 != null && CollectionUtils.isNotEmpty(clsmas03.getIdocList())) {
            consolidatedIdocList.addAll(clsmas03.getIdocList());
        }
        if (zmdeClfmas01Ext001 != null && CollectionUtils.isNotEmpty(zmdeClfmas01Ext001.getIdocList())) {
            consolidatedIdocList.addAll(zmdeClfmas01Ext001.getIdocList());
        }
        final DeleteParseResultsWrapper wrapper = new DeleteParseResultsWrapper();
        consolidatedIdocList.stream().filter(i0006MessageValidator::isValidLocationGroupOrIdoc)
                .filter(this::isLocationGroupToDelete)
                .forEach(idoc -> collectParseResultsToWrapper(idoc, wrapper));
        return wrapper;
    }

    private void collectParseResultsToWrapper(I0006Message.Idoc idoc, DeleteParseResultsWrapper wrapper) {
        I0006Message.E1klahm e1klahm = idoc.getE1klahm();
        I0006Message.E10clfm e1oclfm = idoc.getE10clfm();
        if (e1klahm != null) {
            wrapper.getLocationGroupMasterIdList().add(e1klahm.getClazz());
        }
        if (e1oclfm != null && CollectionUtils.isNotEmpty(e1oclfm.getE1ksskmList())) { // delete of Location's groups
            int sapSiteCodeLength = StringUtils.length(e1oclfm.getObjek());
            if (sapSiteCodeLength < 4) {
                logger.error("invalid sapsite code {}", e1oclfm.getObjek());
                return;
            }
            final String sapSiteCode = StringUtils.substring(e1oclfm.getObjek(),  - 4);
            GlnToSapSiteCodeCache cacheEntry = cacheLoader.getGlnToSapSiteCodeCacheList().stream()
                    .filter(glnToSapSiteCode -> glnToSapSiteCode.getValue().equals(sapSiteCode)).findFirst().orElse(null);
            if (cacheEntry == null) {
                logger.error("No GLN exists in cache for sap site code {}", sapSiteCode);
                return;
            } else {
                updateParentGroup(wrapper, e1oclfm, cacheEntry);
            }
        } else {
            LoggingConstants.logRequiredAttributeMsg("e1klahm");
            LoggingConstants.logRequiredAttributeMsg("e1oclfm");
        }
    }

    private void updateParentGroup(DeleteParseResultsWrapper wrapper, I0006Message.E10clfm e1oclfm, GlnToSapSiteCodeCache cacheEntry) {

        String locationId = cacheEntry.getId();
        List<GlnLocationGroups.ParentGroup> parentGroupList = new ArrayList<>();
        for (I0006Message.E1ksskm e1ksskm : e1oclfm.getE1ksskmList()) {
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
        wrapper.getLocationIdParentGroupMap().put(locationId, parentGroupList);
    }

    private boolean isLocationGroupToDelete(final I0006Message.Idoc idoc) {
        boolean isE1klahmToDelete = false;
        boolean isE1oclfmToDelete = false;
        I0006Message.E1klahm e1klahm = idoc.getE1klahm();
        I0006Message.E10clfm e1oclfm = idoc.getE10clfm();
        if (e1klahm != null && StringUtils.endsWith(e1klahm.getMsgfn(), DELETE_FLAG)) {
            isE1klahmToDelete = true;
        }
        if (e1oclfm != null && StringUtils.endsWith(e1oclfm.getMsgfn(), DELETE_FLAG)) {
            isE1oclfmToDelete = true;
        }
        return (isE1klahmToDelete || isE1oclfmToDelete);
    }
}