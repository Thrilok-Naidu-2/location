package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.GlnLocationGroups;
import com.marksandspencer.extractor.domain.common.ParentGroupType;
import com.marksandspencer.extractor.domain.wrappers.DeleteParseResultsWrapper;
import com.marksandspencer.extractor.kafka.LocationGroupsExtractor;
import com.marksandspencer.extractor.parser.I0006MessageDeletionParser;
import com.marksandspencer.extractor.repository.LocationGroupRepository;
import com.marksandspencer.extractor.repository.GlnLocationGroupsRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


@Component
public class LocationGroupDeletionHandler {

    public static final String LOGGING_FIELD_DELETIONIDS = "deletionIds";

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private CacheLoader cacheLoader;

    @Autowired
    private I0006MessageDeletionParser i0006MessageDeletionParser;

    @Autowired
    private LocationGroupRepository locationGroupRepository;

    @Autowired
    private GlnLocationGroupsRepository glnLocationGroupsRepository;

    public void processMessage(final I0006Message message) {
        DeleteParseResultsWrapper parseResultWrapper = this.i0006MessageDeletionParser.parse(message);
        List<String> locationGroupIdList = parseResultWrapper.getLocationGroupMasterIdList();
        Map<String, List<GlnLocationGroups.ParentGroup>> locationIdParentGroupMap = parseResultWrapper.getLocationIdParentGroupMap();
        locationIdParentGroupMap.forEach((locationId, parentGroupList) -> {
            GlnLocationGroups glnLocationGroups = glnLocationGroupsRepository.findOne(locationId);
            if (glnLocationGroups != null) {
                for (GlnLocationGroups.ParentGroup parentGroup : parentGroupList) {
                    deleteLocationsGroups(glnLocationGroups, parentGroup);
                }
                if (CollectionUtils.isEmpty(glnLocationGroups.getParentGroups())) {
                    glnLocationGroupsRepository.delete(locationId);
                } else {
                    glnLocationGroups.setLastUpdated(null);
                    glnLocationGroups.getOffsets().add(MDC.get(LocationGroupsExtractor.MDC_KEY_OFFSET));
                    glnLocationGroupsRepository.save(glnLocationGroups);
                }
            }
        });
        locationGroupIdList.forEach(this::deleteLocationGroupMaster);

    }

    private void deleteLocationsGroups(GlnLocationGroups glnLocationGroups, GlnLocationGroups.ParentGroup parentGroup) {
        GlnLocationGroups.ParentGroup existingParentGroup = glnLocationGroups.getParentGroups().stream().filter(
                currentParentGroup -> parentGroup.getParentGroupId().equals(currentParentGroup.getParentGroupId())).findAny().orElse(null);
        if (existingParentGroup == null) {
            updateDeletedParentGroup(glnLocationGroups, parentGroup);
        } else {
            for (GlnLocationGroups.ParentGroup.Group group: parentGroup.getGroups()) {
                GlnLocationGroups.ParentGroup.Group existingGroupToDelete = existingParentGroup.getGroups().stream().filter(
                        currentDeletedGroup -> group.getGroupId().equals(currentDeletedGroup.getGroupId())).findAny().orElse(null);
                if (existingGroupToDelete == null) {
                    updateDeletedGroup(glnLocationGroups, parentGroup.getParentGroupId(), group);
                } else {
                    existingParentGroup.getGroups().remove(existingGroupToDelete);
                    cleanupEmptyParentGroup(glnLocationGroups, existingParentGroup);
                }
            }
        }
    }

    private void cleanupEmptyParentGroup(GlnLocationGroups glnLocationGroups, GlnLocationGroups.ParentGroup existingParentGroup) {
        if (CollectionUtils.isEmpty(existingParentGroup.getGroups())) {
            glnLocationGroups.getParentGroups().remove(existingParentGroup);
        }
    }

    private void updateDeletedGroup(GlnLocationGroups existingGlnLocationGroups, ParentGroupType parentGroupId, GlnLocationGroups.ParentGroup.Group group) {
        if (CollectionUtils.isEmpty(existingGlnLocationGroups.getDeletedParentGroups())) {
            existingGlnLocationGroups.setDeletedParentGroups(new ArrayList<>());
            GlnLocationGroups.ParentGroup newDeletedParentGroup = new GlnLocationGroups.ParentGroup();
            newDeletedParentGroup.setParentGroupId(parentGroupId);
            newDeletedParentGroup.setGroups(new ArrayList());
            newDeletedParentGroup.getGroups().add(group);
            existingGlnLocationGroups.getDeletedParentGroups().add(newDeletedParentGroup);
        } else {
            GlnLocationGroups.ParentGroup existingDeletedParentGroup = existingGlnLocationGroups.getDeletedParentGroups().stream().filter(
                    currentDeletedParentGroup -> parentGroupId.equals(currentDeletedParentGroup.getParentGroupId())).findAny().orElse(null);
            if (existingDeletedParentGroup == null) {
                GlnLocationGroups.ParentGroup newDeletedParentGroup = new GlnLocationGroups.ParentGroup();
                newDeletedParentGroup.setParentGroupId(parentGroupId);
                newDeletedParentGroup.setGroups(new ArrayList());
                newDeletedParentGroup.getGroups().add(group);
                existingGlnLocationGroups.getDeletedParentGroups().add(newDeletedParentGroup);
            } else {
                existingDeletedParentGroup.getGroups().add(group);
            }

        }
    }

    private void updateDeletedParentGroup(GlnLocationGroups existingGlnLocationGroups, GlnLocationGroups.ParentGroup parentGroup) {
        if (CollectionUtils.isEmpty(existingGlnLocationGroups.getDeletedParentGroups())) {
            existingGlnLocationGroups.setDeletedParentGroups(new ArrayList<>());
            existingGlnLocationGroups.getDeletedParentGroups().add(parentGroup);
        } else {
            GlnLocationGroups.ParentGroup existingDeletedParentGroup = existingGlnLocationGroups.getDeletedParentGroups().stream().filter(
                    currentDeletedParentGroup -> parentGroup.getParentGroupId().equals(currentDeletedParentGroup.getParentGroupId())).findAny().orElse(null);
            if (existingDeletedParentGroup == null) {
                existingGlnLocationGroups.getDeletedParentGroups().add(parentGroup);
            } else {
                existingDeletedParentGroup.getGroups().addAll(parentGroup.getGroups());
            }
        }
    }

    private void deleteLocationGroupMaster(String id) {
        try {
            locationGroupRepository.delete(id);
        } catch (Exception e) {
            logger.error("Deletion of location group with ID: " + id + " failed", e);
        }
    }
}
