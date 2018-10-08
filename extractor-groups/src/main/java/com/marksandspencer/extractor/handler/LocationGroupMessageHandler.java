package com.marksandspencer.extractor.handler;

import static com.marksandspencer.extractor.parser.I0006MessageParser.CREATED_TIMESTAMP;

import com.marksandspencer.extractor.domain.common.GroupIdTime;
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
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LocationGroupMessageHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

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
            final String sapSiteCode = glnLocationGroupMessage.getGln();
            if (sapSiteCode.length() < 4) {
                logger.debug("Invalid SAP site code " + glnLocationGroupMessage.getGln());
                continue;
            }
            final String trimmedSapSiteCode = StringUtils.substring(sapSiteCode,  - 4);
            GlnToSapSiteCodeCache cacheEntry = this.cacheLoader.getGlnToSapSiteCodeCacheList().stream()
                    .filter(glnToSapSiteCode -> glnToSapSiteCode.getValue().equals(trimmedSapSiteCode)).findFirst().orElse(null);
            if (cacheEntry == null) {
                logger.debug("No GLN found for SAP site code " + sapSiteCode);
                continue;
            } else {
                glnLocationGroupMessage.setGln(cacheEntry.getId());
            }
            GlnLocationGroups existingGlnLocationGroups = glnLocationGroupsRepository.findOne(glnLocationGroupMessage.getGln());
            if (existingGlnLocationGroups == null) {
                persistNewGlnLoationGroups(glnLocationGroupMessage, messageMetaData, groupIdGroupNameMap);
            } else {
                if (CollectionUtils.isEmpty(existingGlnLocationGroups.getOffsets()) || !existingGlnLocationGroups.getOffsets().contains((String) messageMetaData.get("offset"))) {
                    persistUpdatedGlnLocationGroups(existingGlnLocationGroups, glnLocationGroupMessage, messageMetaData, groupIdGroupNameMap);
                } else {
                    logger.debug("This message, at offset is " + messageMetaData.get("offset") + " already processed");
                }
            }
        }
    }

    private void persistUpdatedGlnLocationGroups(GlnLocationGroups existingGlnLocationGroups, GlnLocationGroupMessage glnLocationGroupMessage, Map<String, Object> messageMetaData, Map<String, String> groupIdGroupNameMap) {
        GlnLocationGroupMessage existingGlnLocationGroupsMessage = flattenGlnLocationGroups(existingGlnLocationGroups);
        for (LocationGroupMessage locationGroupMessage : glnLocationGroupMessage.getLocationGroupMessageList()) {
            locationGroupMessage.setLocationGroupName(getLocationGroupNameForLocationId(groupIdGroupNameMap, locationGroupMessage.getLocationGroupId()));
            LocationGroupMessage existingLocationGroupMessage = existingGlnLocationGroupsMessage.getLocationGroupMessageList().stream().filter(
                    currentLocationGroupMessage -> StringUtils.equals(locationGroupMessage.getLocationGroupId(), currentLocationGroupMessage.getLocationGroupId())).findAny().orElse(null);
            if (existingLocationGroupMessage == null) {         // Incoming location not existing
                if (locationGroupMessage.getOperation() == CrudOperation.CREATE_UPDATE) {   // incoming operation is to create a none existing location group
                    if (CollectionUtils.isNotEmpty(existingGlnLocationGroupsMessage.getDeletedGroupIdTimeList())) {
                        GroupIdTime existingDeletedGroupIdTime = existingGlnLocationGroupsMessage.getDeletedGroupIdTimeList().stream().filter(
                                currentGroupIdTime -> StringUtils.equals(locationGroupMessage.getLocationGroupId(), currentGroupIdTime.getGroupId())).findAny().orElse(null);
                        if (existingDeletedGroupIdTime == null || (StringUtils.equals(locationGroupMessage.getLocationGroupId(), existingDeletedGroupIdTime.getGroupId()) && existingDeletedGroupIdTime.getUpdatedTime().isBefore((Instant) messageMetaData.get(CREATED_TIMESTAMP)))) {
                            existingGlnLocationGroupsMessage.getLocationGroupMessageList().add(locationGroupMessage);
                        } else {
                            existingGlnLocationGroupsMessage.getDeletedGroupIdTimeList().remove(existingDeletedGroupIdTime);
                        }
                    } else {
                        existingGlnLocationGroupsMessage.getLocationGroupMessageList().add(locationGroupMessage);
                    }

                } else if (locationGroupMessage.getOperation() == CrudOperation.DELETE) {
                    if (CollectionUtils.isEmpty(existingGlnLocationGroupsMessage.getDeletedGroupIdTimeList())) {
                        existingGlnLocationGroupsMessage.setDeletedGroupIdTimeList(new ArrayList<>());
                    }
                    existingGlnLocationGroupsMessage.getDeletedGroupIdTimeList().add(
                            new GroupIdTime(locationGroupMessage.getLocationGroupId(), (Instant) messageMetaData.get(CREATED_TIMESTAMP)));
                }
            } else {
                if (locationGroupMessage.getOperation() == CrudOperation.CREATE_UPDATE) {
                    if (CollectionUtils.isEmpty(existingGlnLocationGroupsMessage.getCreatedGroupIdTimeList())) {
                        existingGlnLocationGroupsMessage.setCreatedGroupIdTimeList(new ArrayList<>());
                    }
                    existingGlnLocationGroupsMessage.getCreatedGroupIdTimeList().add(
                            new GroupIdTime(locationGroupMessage.getLocationGroupId(), (Instant) messageMetaData.get(CREATED_TIMESTAMP)));

                } else if (locationGroupMessage.getOperation() == CrudOperation.DELETE) {
                    if (CollectionUtils.isNotEmpty(existingGlnLocationGroupsMessage.getCreatedGroupIdTimeList())) {
                        GroupIdTime existingCreatedGroupIdTime = existingGlnLocationGroupsMessage.getCreatedGroupIdTimeList().stream().filter(
                                currentGroupIdTime -> StringUtils.equals(locationGroupMessage.getLocationGroupId(), currentGroupIdTime.getGroupId())).findAny().orElse(null);
                        if (existingCreatedGroupIdTime == null || (StringUtils.equals(locationGroupMessage.getLocationGroupId(), existingCreatedGroupIdTime.getGroupId()) && existingCreatedGroupIdTime.getUpdatedTime().isBefore((Instant) messageMetaData.get(CREATED_TIMESTAMP)))) {
                            existingGlnLocationGroupsMessage.getLocationGroupMessageList().remove(locationGroupMessage);
                        } else {
                            existingGlnLocationGroupsMessage.getCreatedGroupIdTimeList().remove(existingCreatedGroupIdTime);
                        }
                    } else {
                        existingGlnLocationGroupsMessage.getLocationGroupMessageList().remove(locationGroupMessage);
                    }
                }
            }
            if (isEmptyLists(existingGlnLocationGroupsMessage)) {
                this.glnLocationGroupsRepository.delete(glnLocationGroupMessage.getGln());
            } else {
                GlnLocationGroups glnLocationGroups = hierarchizeGlnLocationGroupMesage(existingGlnLocationGroupsMessage);
                updateGlnLocationGroupsMetaData(glnLocationGroups, messageMetaData);
                this.glnLocationGroupsRepository.save(glnLocationGroups);
            }
        }
    }

    private boolean isEmptyLists(GlnLocationGroupMessage existingGlnLocationGroupsMessage) {
        boolean isEmptyLocationGroupList = false;
        int numberOfEmptyList = 0;
        if (CollectionUtils.isEmpty(existingGlnLocationGroupsMessage.getLocationGroupMessageList())) {
            isEmptyLocationGroupList = true;
        }
        if (CollectionUtils.isEmpty(existingGlnLocationGroupsMessage.getCreatedGroupIdTimeList())) {
            existingGlnLocationGroupsMessage.setCreatedGroupIdTimeList(null);
            numberOfEmptyList += 1;
        }
        if (CollectionUtils.isEmpty(existingGlnLocationGroupsMessage.getDeletedGroupIdTimeList())) {
            existingGlnLocationGroupsMessage.setDeletedGroupIdTimeList(null);
            numberOfEmptyList += 1;
        }
        return isEmptyLocationGroupList && numberOfEmptyList == 2;
    }

    private void persistNewGlnLoationGroups(GlnLocationGroupMessage glnLocationGroupMessage, Map<String, Object> messageMetaData, Map<String, String> groupIdGroupNameMap) {
        for (LocationGroupMessage locationGroupMessage : glnLocationGroupMessage.getLocationGroupMessageList()) {
            locationGroupMessage.setLocationGroupName(getLocationGroupNameForLocationId(groupIdGroupNameMap, locationGroupMessage.getLocationGroupId()));
        }
        GlnLocationGroups glnLocationGroups = hierarchizeGlnLocationGroupMesage(glnLocationGroupMessage);
        updateGlnLocationGroupsMetaData(glnLocationGroups, messageMetaData);
        this.glnLocationGroupsRepository.save(glnLocationGroups);
    }

    private String getLocationGroupNameForLocationId(Map<String, String> groupIdGroupNameMap, String groupId) {
        String locationGroupName = groupIdGroupNameMap.get(groupId);
        if (locationGroupName == null) {
            LocationGroup locationGroup = this.locationGroupRepository.findOne(groupId);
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
        }
        glnLocationGroup.getOffsets().add(String.valueOf(messageMetaData.get("offset")));
    }

    private void persistLocationGroupList(List<LocationGroupMessage> locationGroupMessageList, Map<String, Object> messageMetaData) {
        for (LocationGroupMessage locationGroupMessage : locationGroupMessageList) {
            if (!isOutOfSequenceLocationGroupMessage(locationGroupMessage.getLocationGroupId(), (Instant) messageMetaData.get(CREATED_TIMESTAMP))) {
                LocationGroup locationGroup = new LocationGroup();
                updateLocationGroupMetaData(locationGroup, messageMetaData);
                locationGroup.setLocationGroupId(locationGroupMessage.getLocationGroupId());
                locationGroup.setParentGroupId(locationGroupMessage.getParentGroupId());
                locationGroup.setGroupName(locationGroupMessage.getLocationGroupName());
                locationGroupRepository.save(locationGroup);
                refreshAffectedGlnLocationGroups(locationGroup);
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
                refreshedGlnLocationGroups.setDeletedParentGroups(matchingOldGlnLocationGroup.getDeletedParentGroups());
                refreshedGlnLocationGroups.setLastUpdatedSource(matchingOldGlnLocationGroup.getLastUpdatedSource());
                refreshedGlnLocationGroups.setOffsets(matchingOldGlnLocationGroup.getOffsets());
                this.glnLocationGroupsRepository.save(refreshedGlnLocationGroups);
            }
        }
    }

    private GlnLocationGroups hierarchizeGlnLocationGroupMesage(GlnLocationGroupMessage glnLocationGroupMessage) {
        GlnLocationGroups glnLocationGroups = new GlnLocationGroups();
        glnLocationGroups.setId(glnLocationGroupMessage.getGln());
        glnLocationGroups.setDeletedGroupIdTimeList(glnLocationGroupMessage.getDeletedGroupIdTimeList());
        glnLocationGroups.setCreatedGroupIdTimeList(glnLocationGroupMessage.getCreatedGroupIdTimeList());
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
            parentGroup.getGroups().add(group);
        }
        return  glnLocationGroups;

    }

    private GlnLocationGroupMessage flattenGlnLocationGroups(GlnLocationGroups glnLocationGroups) {
        GlnLocationGroupMessage glnLocationGroupMessage = new GlnLocationGroupMessage();
        glnLocationGroupMessage.setGln(glnLocationGroups.getId());
        glnLocationGroupMessage.setDeletedGroupIdTimeList(glnLocationGroups.getDeletedGroupIdTimeList());
        glnLocationGroupMessage.setCreatedGroupIdTimeList(glnLocationGroups.getCreatedGroupIdTimeList());
        glnLocationGroupMessage.setOffsets(glnLocationGroups.getOffsets());
        List<LocationGroupMessage> locationGroupMessageList = new ArrayList();
        for (GlnLocationGroups.ParentGroup parentGroup :glnLocationGroups.getParentGroups()) {
            for (GlnLocationGroups.ParentGroup.Group group : parentGroup.getGroups()) {
                LocationGroupMessage locationGroupMessage = new LocationGroupMessage();
                locationGroupMessage.setParentGroupId(parentGroup.getParentGroupId());
                locationGroupMessage.setLocationGroupId(group.getGroupId());
                locationGroupMessage.setLocationGroupName(group.getName());
                locationGroupMessageList.add(locationGroupMessage);
            }
        }
        glnLocationGroupMessage.setLocationGroupMessageList(locationGroupMessageList);
        return glnLocationGroupMessage;
    }

    private boolean isOutOfSequenceLocationGroupMessage(String newLocationGroupId, Instant lastUpdatedSourceOfNewLocationGroup) {
        LocationGroup existingLocationGroup = locationGroupRepository.findOne(newLocationGroupId);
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