package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.GlnLocationGroups;
import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.domain.wrapper.CrudOperation;
import com.marksandspencer.extractor.domain.wrapper.GlnLocationGroupMessage;
import com.marksandspencer.extractor.domain.wrapper.LocationGroupMessage;
import com.marksandspencer.extractor.domain.wrapper.MessageWrapper;
import com.marksandspencer.extractor.parser.I0006MessageParser;
import com.marksandspencer.extractor.repository.GlnLocationGroupsRepository;
import com.marksandspencer.extractor.repository.LocationGroupRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.marksandspencer.extractor.parser.I0006MessageParser.CREATED_TIMESTAMP;

@Component
public class LocationGroupMessageHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String MDC_KEY_GLN_LOCATION_GROUP_ID = "glnlocationGroupId";

    private I0006MessageParser i0006MessageParser;

    private LocationGroupRepository locationGroupRepository;

    private GlnLocationGroupsRepository glnLocationGroupsRepository;

    private CacheLoader cacheLoader;

    @Autowired
    public LocationGroupMessageHandler(I0006MessageParser i0006MessageParser, LocationGroupRepository locationGroupRepository,
                                       GlnLocationGroupsRepository glnLocationGroupsRepository, CacheLoader cacheLoader) {
        this.i0006MessageParser = i0006MessageParser;
        this.locationGroupRepository = locationGroupRepository;
        this.glnLocationGroupsRepository = glnLocationGroupsRepository;
        this.cacheLoader = cacheLoader;
    }

    public void processMessage(final I0006Message message, Map<String, String> metaDataMap) {
        MessageWrapper messageWrapper = this.i0006MessageParser.parseData(message);
        Map<String, Object> messageMetaData = this.i0006MessageParser.parseMetaData(message);
        messageMetaData.putAll(metaDataMap);
        if (CollectionUtils.isNotEmpty(messageWrapper.getLocationGroupMessageList())) {
            persistLocationGroupList(messageWrapper.getLocationGroupMessageList(), messageMetaData);
        }
        if (CollectionUtils.isNotEmpty(messageWrapper.getGlnLocationGroupMessageList())) {
            persistGlnLocationGroupMessageList(messageWrapper.getGlnLocationGroupMessageList(), messageMetaData);
        }

    }

    private void persistGlnLocationGroupMessageList(List<GlnLocationGroupMessage> glnLocationGroupMessageList, Map<String, Object> messageMetaData) {
        Map<String, String> groupIdGroupNameMap = new HashMap();
        for (GlnLocationGroupMessage glnLocationGroupMessage : glnLocationGroupMessageList) {
            if (!hasReplacedSapSiteCodeWithGln(glnLocationGroupMessage)) {
                continue;
            }
            MDC.put(MDC_KEY_GLN_LOCATION_GROUP_ID, glnLocationGroupMessage.getGln());
            GlnLocationGroups existingGlnLocationGroups = glnLocationGroupsRepository
                    .findById(glnLocationGroupMessage.getGln())
                    .orElse(null);
            if (existingGlnLocationGroups == null) {
                persistNewGlnLoationGroups(glnLocationGroupMessage, messageMetaData, groupIdGroupNameMap);
            } else {
                if (CollectionUtils.isEmpty(existingGlnLocationGroups.getOffsets()) || (!existingGlnLocationGroups.getOffsets().contains(String.valueOf(messageMetaData.get("offset"))))) {
                    persistUpdatedGlnLocationGroups(existingGlnLocationGroups, glnLocationGroupMessage, messageMetaData, groupIdGroupNameMap);
                } else {
                    logger.debug("This message, at offset is " + messageMetaData.get("offset") + " already processed");
                }
            }
            MDC.remove(MDC_KEY_GLN_LOCATION_GROUP_ID);
        }
    }

    private boolean hasReplacedSapSiteCodeWithGln(GlnLocationGroupMessage glnLocationGroupMessage) {
        final String sapSiteCode = glnLocationGroupMessage.getGln();
        if (sapSiteCode.length() < 4) {
            logger.warn("Invalid SAP site code " + glnLocationGroupMessage.getGln());
            return false;
        }
        final String trimmedSapSiteCode = StringUtils.substring(sapSiteCode,  - 4);
        GlnToSapSiteCodeCache cacheEntry = this.cacheLoader.getGlnToSapSiteCodeCacheList().stream()
                .filter(glnToSapSiteCode -> glnToSapSiteCode.getValue().equals(trimmedSapSiteCode)).findFirst().orElse(null);
        if (cacheEntry == null) {
            this.cacheLoader.refreshSapSiteCodeToGlnCache();
            cacheEntry = this.cacheLoader.getGlnToSapSiteCodeCacheList().stream()
                    .filter(glnToSapSiteCode -> glnToSapSiteCode.getValue().equals(trimmedSapSiteCode)).findFirst().orElse(null);
            if (cacheEntry == null) {
                logger.warn("No GLN found for SAP site code " + sapSiteCode);
                return false;
            }
        }
        glnLocationGroupMessage.setGln(cacheEntry.getId());
        return true;
    }

    private void persistUpdatedGlnLocationGroups(GlnLocationGroups existingGlnLocationGroups, GlnLocationGroupMessage glnLocationGroupMessageToProcess, Map<String, Object> messageMetaData, Map<String, String> groupIdGroupNameMap) {
        GlnLocationGroupMessage existingGlnLocationGroupsMessage = flattenGlnLocationGroups(existingGlnLocationGroups);
        for (LocationGroupMessage locationGroupMessageToProcess : glnLocationGroupMessageToProcess.getLocationGroupMessageList()) {
            locationGroupMessageToProcess.setLocationGroupName(getLocationGroupNameForLocationId(groupIdGroupNameMap, locationGroupMessageToProcess.getLocationGroupId()));
            LocationGroupMessage existingLocationGroupMessage = existingGlnLocationGroupsMessage.getLocationGroupMessageList().stream().filter(
                    currentLocationGroupMessage -> StringUtils.equals(locationGroupMessageToProcess.getLocationGroupId(), currentLocationGroupMessage.getLocationGroupId())).findAny().orElse(null);
            if (existingLocationGroupMessage == null) {         // Incoming location not existing
                if (locationGroupMessageToProcess.getOperation() == CrudOperation.CREATE_UPDATE
                        && locationGroupMessageToProcess.getStatus() != CrudOperation.DELETE) {   // incoming operation is to create a none existing location group
                    if (!locationGroupMessageToProcess.getLastUpdatedSource().isBefore(existingGlnLocationGroupsMessage.getLastUpdatedSource())) {
                        existingGlnLocationGroupsMessage.getLocationGroupMessageList().add(locationGroupMessageToProcess);
                    }
                }
            } else {
                if (locationGroupMessageToProcess.getOperation() == CrudOperation.DELETE
                        || locationGroupMessageToProcess.getStatus() == CrudOperation.DELETE) {
                    if (!locationGroupMessageToProcess.getLastUpdatedSource().isBefore(existingLocationGroupMessage.getLastUpdatedSource())) {
                        existingGlnLocationGroupsMessage.getLocationGroupMessageList().remove(locationGroupMessageToProcess);
                    }
                } else if (locationGroupMessageToProcess.getOperation() == CrudOperation.CREATE_UPDATE) {
                    existingLocationGroupMessage.setLastUpdatedSource(locationGroupMessageToProcess.getLastUpdatedSource());
                }
            }
        }
        if (CollectionUtils.isEmpty(existingGlnLocationGroupsMessage.getLocationGroupMessageList())) {
            this.glnLocationGroupsRepository.deleteById(glnLocationGroupMessageToProcess.getGln());
            logger.info("Existing GLN Location Group deleted successfully.");
        } else {
            GlnLocationGroups glnLocationGroups = hierarchizeGlnLocationGroupMesage(existingGlnLocationGroupsMessage);
            updateGlnLocationGroupsMetaData(glnLocationGroups, messageMetaData);
            this.glnLocationGroupsRepository.save(glnLocationGroups);
            logger.info("Existing GLN Location Group updated successfully.");
        }
    }

    private void persistNewGlnLoationGroups(GlnLocationGroupMessage glnLocationGroupMessage, Map<String, Object> messageMetaData, Map<String, String> groupIdGroupNameMap) {
        final List<LocationGroupMessage> locationGroupMessageList =
                glnLocationGroupMessage.getLocationGroupMessageList()
                .stream()
                .filter(locationGroupMessage -> (locationGroupMessage.getStatus() == CrudOperation.CREATE_UPDATE
                        && locationGroupMessage.getOperation() != CrudOperation.DELETE))
                        .map(locationGroupMessage -> {
                            locationGroupMessage
                                    .setLocationGroupName(getLocationGroupNameForLocationId(groupIdGroupNameMap,
                                            locationGroupMessage.getLocationGroupId()));
                            return locationGroupMessage;
                        })
                .collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(locationGroupMessageList)) {
            glnLocationGroupMessage.setLocationGroupMessageList(locationGroupMessageList);
            GlnLocationGroups glnLocationGroups = hierarchizeGlnLocationGroupMesage(glnLocationGroupMessage);
            updateGlnLocationGroupsMetaData(glnLocationGroups, messageMetaData);
            this.glnLocationGroupsRepository.save(glnLocationGroups);
            logger.info("New GLN Location Group saved successfully.");
        }
    }

    private String getLocationGroupNameForLocationId(Map<String, String> groupIdGroupNameMap, String groupId) {
        String locationGroupName = groupIdGroupNameMap.get(groupId);
        if (locationGroupName == null) {
            LocationGroup locationGroup = this.locationGroupRepository
                    .findById(groupId)
                    .orElse(null);
            if (locationGroup == null) {
                locationGroupName = "Not Available";
            } else {
                locationGroupName = locationGroup.getGroupName();
            }
            groupIdGroupNameMap.put(groupId, locationGroupName);
        }
        return locationGroupName;
    }

    private void updateGlnLocationGroupsMetaData(GlnLocationGroups glnLocationGroup, Map<String, Object> messageMetaData) {
        glnLocationGroup.setMessageId((String) messageMetaData.get("messageId"));
        glnLocationGroup.setLastUpdatedSource((Instant) messageMetaData.get(CREATED_TIMESTAMP));
        if (CollectionUtils.isEmpty(glnLocationGroup.getOffsets())) {
            glnLocationGroup.setOffsets(new ArrayList<>());
            glnLocationGroup.getOffsets().add(String.valueOf(messageMetaData.get("offset")));
        } else {
            String offset = String.valueOf(messageMetaData.get("offset"));
            if (!glnLocationGroup.getOffsets().contains(offset)) {
                glnLocationGroup.getOffsets().add(offset);
            }
        }
    }

    private void persistLocationGroupList(List<LocationGroupMessage> locationGroupMessageList, Map<String, Object> messageMetaData) {
        for (LocationGroupMessage locationGroupMessage : locationGroupMessageList) {
            if (!isOutOfSequenceLocationGroupMessage(locationGroupMessage.getLocationGroupId(), (Instant) messageMetaData.get(CREATED_TIMESTAMP))) {
                if (locationGroupMessage.getOperation() == CrudOperation.CREATE_UPDATE) {
                    LocationGroup locationGroup = new LocationGroup();
                    updateLocationGroupMetaData(locationGroup, messageMetaData);
                    locationGroup.setLocationGroupId(locationGroupMessage.getLocationGroupId());
                    locationGroup.setParentGroupId(locationGroupMessage.getParentGroupId());
                    locationGroup.setGroupName(locationGroupMessage.getLocationGroupName());
                    locationGroupRepository.save(locationGroup);
                    List<LocationGroup> locationGroup1 = locationGroupRepository.findAll();
                    logger.info("Location group saved successfully");
                    refreshAffectedGlnLocationGroups(locationGroup);

                } else if (locationGroupMessage.getOperation() == CrudOperation.DELETE) {
                    locationGroupRepository.deleteById(locationGroupMessage.getLocationGroupId());
                    logger.info("locationGroup is deleted {}", locationGroupMessage.getLocationGroupId());
                } else {
                    logger.warn("Not a valid operationType - {}", locationGroupMessage.getOperation());
                }
            }
        }
    }

    private void refreshAffectedGlnLocationGroups(LocationGroup locationGroup) {
        List<GlnLocationGroups> glnLocationGroupsList = this.glnLocationGroupsRepository.findByGroupId(locationGroup.getLocationGroupId());
        if (CollectionUtils.isNotEmpty(glnLocationGroupsList)) {
            List<GlnLocationGroupMessage> glnLocationGroupMessagesList = glnLocationGroupsList.stream().map(
                    this::flattenGlnLocationGroups).collect(Collectors.toList());
            for (GlnLocationGroupMessage glnLocationGroupMessages : glnLocationGroupMessagesList) {
                glnLocationGroupMessages.getLocationGroupMessageList().stream().forEach(glnLocationGroupMessage -> {
                    if (StringUtils.equals(locationGroup.getLocationGroupId(), glnLocationGroupMessage.getLocationGroupId())) {
                        glnLocationGroupMessage.setLocationGroupName(locationGroup.getGroupName());
                        glnLocationGroupMessage.setParentGroupId(locationGroup.getParentGroupId());
                    }
                });
            }
            List<GlnLocationGroups> refreshedGlnLocationGroupsList = glnLocationGroupMessagesList.stream().map(
                    this::hierarchizeGlnLocationGroupMesage).collect(Collectors.toList());
            populateMetaDataOnGlnLocationGroupsListAndPersist(refreshedGlnLocationGroupsList, glnLocationGroupsList);
        }
    }

    private void populateMetaDataOnGlnLocationGroupsListAndPersist(List<GlnLocationGroups> refreshedGlnLocationGroupsList, List<GlnLocationGroups> oldGlnLocationGroupsList) {
        for (GlnLocationGroups refreshedGlnLocationGroups :refreshedGlnLocationGroupsList) {
            GlnLocationGroups matchingOldGlnLocationGroup = oldGlnLocationGroupsList.stream().filter(
                    oldGlnLocationGroups ->  StringUtils.equals(refreshedGlnLocationGroups.getId(), oldGlnLocationGroups.getId())).findAny().orElse(null);
            if (matchingOldGlnLocationGroup != null) {
                refreshedGlnLocationGroups.setMessageId(matchingOldGlnLocationGroup.getMessageId());
                refreshedGlnLocationGroups.setLastUpdatedSource(matchingOldGlnLocationGroup.getLastUpdatedSource());
                refreshedGlnLocationGroups.setOffsets(matchingOldGlnLocationGroup.getOffsets());
                this.glnLocationGroupsRepository.save(refreshedGlnLocationGroups);
            }
        }
    }

    private GlnLocationGroups hierarchizeGlnLocationGroupMesage(GlnLocationGroupMessage glnLocationGroupMessage) {
        GlnLocationGroups glnLocationGroups = new GlnLocationGroups();
        glnLocationGroups.setId(glnLocationGroupMessage.getGln());
        glnLocationGroups.setOffsets(glnLocationGroupMessage.getOffsets());
        glnLocationGroups.setParentGroups(new ArrayList());
        for (LocationGroupMessage locationGroupMessage: glnLocationGroupMessage.getLocationGroupMessageList()) {
            GlnLocationGroups.ParentGroup parentGroup = glnLocationGroups.getParentGroups().stream().filter(
                    currentParentGroup -> locationGroupMessage.getParentGroupId() == currentParentGroup.getParentGroupId()).findAny().orElse(null);
            if (parentGroup == null) {
                parentGroup = new GlnLocationGroups.ParentGroup();
                parentGroup.setParentGroupId(locationGroupMessage.getParentGroupId());
                parentGroup.setGroups(new ArrayList());
                glnLocationGroups.getParentGroups().add(parentGroup);
            }
            GlnLocationGroups.ParentGroup.Group group = new GlnLocationGroups.ParentGroup.Group();
            group.setGroupId(locationGroupMessage.getLocationGroupId());
            group.setName(locationGroupMessage.getLocationGroupName());
            group.setLastUpdatedSource(locationGroupMessage.getLastUpdatedSource());
            parentGroup.getGroups().add(group);
        }
        return  glnLocationGroups;

    }

    private GlnLocationGroupMessage flattenGlnLocationGroups(GlnLocationGroups glnLocationGroups) {
        GlnLocationGroupMessage glnLocationGroupMessage = new GlnLocationGroupMessage();
        glnLocationGroupMessage.setGln(glnLocationGroups.getId());
        glnLocationGroupMessage.setOffsets(glnLocationGroups.getOffsets());
        glnLocationGroupMessage.setLastUpdatedSource(glnLocationGroups.getLastUpdatedSource());
        List<LocationGroupMessage> locationGroupMessageList = new ArrayList();
        for (GlnLocationGroups.ParentGroup parentGroup :glnLocationGroups.getParentGroups()) {
            for (GlnLocationGroups.ParentGroup.Group group : parentGroup.getGroups()) {
                LocationGroupMessage locationGroupMessage = new LocationGroupMessage();
                locationGroupMessage.setParentGroupId(parentGroup.getParentGroupId());
                locationGroupMessage.setLocationGroupId(group.getGroupId());
                locationGroupMessage.setLocationGroupName(group.getName());
                locationGroupMessage.setLastUpdatedSource(group.getLastUpdatedSource());
                locationGroupMessageList.add(locationGroupMessage);
            }
        }
        glnLocationGroupMessage.setLocationGroupMessageList(locationGroupMessageList);
        return glnLocationGroupMessage;
    }

    private boolean isOutOfSequenceLocationGroupMessage(String newLocationGroupId, Instant lastUpdatedSourceOfNewLocationGroup) {
        LocationGroup existingLocationGroup = locationGroupRepository
                .findById(newLocationGroupId)
                .orElse(null);
        boolean isOutofSequence;
        if (existingLocationGroup == null) {
            isOutofSequence = false;
        } else {
            isOutofSequence = lastUpdatedSourceOfNewLocationGroup.isBefore(existingLocationGroup.getLastUpdatedSource());
        }
        return isOutofSequence;
    }

    private void updateLocationGroupMetaData(LocationGroup locationGroup, Map<String, Object> metaDataMap) {
        locationGroup.setMessageId((String) metaDataMap.get("messageId"));
        locationGroup.setLastUpdatedSource((Instant) metaDataMap.get(CREATED_TIMESTAMP));
        locationGroup.setOffset((String) metaDataMap.get("offset"));
    }

}