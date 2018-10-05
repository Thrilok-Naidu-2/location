package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.LocationsGroups;
import com.marksandspencer.extractor.domain.persistence.ParentGroupType;
import com.marksandspencer.extractor.domain.wrappers.DeleteParseResultsWrapper;
import com.marksandspencer.extractor.kafka.LocationGroupsExtractor;
import com.marksandspencer.extractor.parser.I0006MessageDeletionParser;
import com.marksandspencer.extractor.repository.LocationGroupMasterRepository;
import com.marksandspencer.extractor.repository.LocationsGroupsRepository;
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
    private LocationGroupMasterRepository locationGroupMasterRepository;

    @Autowired
    private LocationsGroupsRepository locationsGroupsRepository;

    public void processMessage(final I0006Message message) {
        DeleteParseResultsWrapper parseResultWrapper = this.i0006MessageDeletionParser.parse(message);
        List<String> locationGroupIdList = parseResultWrapper.getLocationGroupMasterIdList();
        Map<String, List<LocationsGroups.ParentGroup>> locationIdParentGroupMap = parseResultWrapper.getLocationIdParentGroupMap();
        locationIdParentGroupMap.forEach((locationId, parentGroupList) -> {
            LocationsGroups locationsGroups = locationsGroupsRepository.findOne(locationId);
            if (locationsGroups != null) {
                for (LocationsGroups.ParentGroup parentGroup : parentGroupList) {
                    deleteLocationsGroups(locationsGroups, parentGroup);
                }
                locationsGroups.setLastUpdated(null);
                locationsGroups.getOffsets().add(MDC.get(LocationGroupsExtractor.MDC_KEY_OFFSET));
                locationsGroupsRepository.save(locationsGroups);
            }
        });
        locationGroupIdList.forEach(this::deleteLocationGroupMaster);

    }

    private void deleteLocationsGroups(LocationsGroups locationsGroups, LocationsGroups.ParentGroup parentGroup) {
        LocationsGroups.ParentGroup existingParentGroup = locationsGroups.getParentGroups().stream().filter(
                currentParentGroup -> parentGroup.getParentGroupId().equals(currentParentGroup.getParentGroupId())).findAny().orElse(null);
        if (existingParentGroup == null) {
            updateDeletedParentGroup(locationsGroups, parentGroup);
        } else {
            for (LocationsGroups.ParentGroup.Group group: existingParentGroup.getGroups()) {
                LocationsGroups.ParentGroup.Group existingGroupToDelete = existingParentGroup.getGroups().stream().filter(
                        currentDeletedGroup -> group.getGroupId().equals(currentDeletedGroup.getGroupId())).findAny().orElse(null);
                if (existingGroupToDelete == null) {
                    updateDeletedGroup(locationsGroups, parentGroup.getParentGroupId(), group);
                } else {
                    existingParentGroup.getGroups().remove(existingGroupToDelete);
                }
            }
        }
    }

    private void updateDeletedGroup(LocationsGroups existingLocationsGroups, ParentGroupType parentGroupId, LocationsGroups.ParentGroup.Group group) {
        if (CollectionUtils.isEmpty(existingLocationsGroups.getDeletedParentGroups())) {
            existingLocationsGroups.setDeletedParentGroups(new ArrayList<>());
            LocationsGroups.ParentGroup newDeletedParentGroup = new LocationsGroups.ParentGroup();
            newDeletedParentGroup.setParentGroupId(parentGroupId);
            newDeletedParentGroup.setGroups(new ArrayList());
            newDeletedParentGroup.getGroups().add(group);
            existingLocationsGroups.getDeletedParentGroups().add(newDeletedParentGroup);
        } else {
            LocationsGroups.ParentGroup existingDeletedParentGroup = existingLocationsGroups.getDeletedParentGroups().stream().filter(
                    currentDeletedParentGroup -> parentGroupId.equals(currentDeletedParentGroup.getParentGroupId())).findAny().orElse(null);
            if (existingDeletedParentGroup == null) {
                LocationsGroups.ParentGroup newDeletedParentGroup = new LocationsGroups.ParentGroup();
                newDeletedParentGroup.setParentGroupId(parentGroupId);
                newDeletedParentGroup.setGroups(new ArrayList());
                newDeletedParentGroup.getGroups().add(group);
                existingLocationsGroups.getDeletedParentGroups().add(newDeletedParentGroup);
            } else {
                existingDeletedParentGroup.getGroups().add(group);
            }

        }
    }

    private void updateDeletedParentGroup(LocationsGroups existingLocationsGroups, LocationsGroups.ParentGroup parentGroup) {
        if (CollectionUtils.isEmpty(existingLocationsGroups.getDeletedParentGroups())) {
            existingLocationsGroups.setDeletedParentGroups(new ArrayList<>());
            existingLocationsGroups.getDeletedParentGroups().add(parentGroup);
        } else {
            LocationsGroups.ParentGroup existingDeletedParentGroup = existingLocationsGroups.getDeletedParentGroups().stream().filter(
                    currentDeletedParentGroup -> parentGroup.getParentGroupId().equals(currentDeletedParentGroup.getParentGroupId())).findAny().orElse(null);
            if (existingDeletedParentGroup == null) {
                existingLocationsGroups.getDeletedParentGroups().add(parentGroup);
            } else {
                existingDeletedParentGroup.getGroups().addAll(parentGroup.getGroups());
            }
        }
    }

    private void deleteLocationGroupMaster(String id) {
        try {
            locationGroupMasterRepository.delete(id);
        } catch (Exception e) {
            logger.error("Deletion of location group with ID: " + id + " failed", e);
        }
    }
}
