package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.domain.persistence.LocationsGroups;
import com.marksandspencer.extractor.domain.wrappers.UpdateParseResultsWrapper;
import com.marksandspencer.extractor.kafka.LocationGroupsExtractor;
import com.marksandspencer.extractor.repository.LocationGroupMasterRepository;
import com.marksandspencer.extractor.repository.LocationsGroupsRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import org.apache.commons.collections.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Component
public class LocationGroupCreateUpdateHandler {

    private static final String MDC_KEY_LOCATION_GROUP_ID = "locationGroupId";

    private Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private CacheLoader cacheLoader;

    private LocationGroupMasterRepository locationGroupMasterRepository;

    private LocationsGroupsRepository locationsGroupsRepository;

    @Autowired
    public LocationGroupCreateUpdateHandler(LocationGroupMasterRepository locationGroupMasterRepository, LocationsGroupsRepository locationsGroupsRepository) {
        this.locationGroupMasterRepository = locationGroupMasterRepository;
        this.locationsGroupsRepository = locationsGroupsRepository;
    }


    public void processLocationGroupList(UpdateParseResultsWrapper parseResultsWrapper) {
        List<LocationGroup> locationGroupMasterMainList = parseResultsWrapper.getLocationGroupList();
        List<LocationsGroups> locationsGroupsMainList = parseResultsWrapper.getLocationsGroupsList();
        if (CollectionUtils.isNotEmpty(locationGroupMasterMainList) && CollectionUtils.isNotEmpty(locationsGroupsMainList)) {
            processLocationGroupMaster(locationGroupMasterMainList);
            processLocationsGroupsList(locationsGroupsMainList);
        } else if (CollectionUtils.isEmpty(locationGroupMasterMainList)) {
            processLocationsGroupsList(locationsGroupsMainList);
        } else if (CollectionUtils.isEmpty(locationsGroupsMainList)) {
            processLocationGroupMaster(locationGroupMasterMainList);
            refreshLocationsGroupsList(locationGroupMasterMainList.get(0).getLastUpdatedSource());
        }
    }

    private void refreshLocationsGroupsList(Instant locationGroupMasterTimeStamp) {
        List<LocationsGroups> locationsGroupsList = this.locationsGroupsRepository.findAll();
        for (LocationsGroups locationsGroups: locationsGroupsList) {
            if (isMoreRecentOrSameAsExisting(locationGroupMasterTimeStamp, locationsGroups.getLastUpdatedSource())) {
                processEachLocationsGroups(locationsGroups);
                locationsGroupsRepository.save(locationsGroups);
            } else {
                logger.info("Location's groups are more recent than location group master. So ignoring");
            }

        }
    }

    private void processLocationsGroupsList(List<LocationsGroups> locationsGroupsMainList) {
        for (LocationsGroups locationsGroups : locationsGroupsMainList) {
            processEachLocationsGroups(locationsGroups);
            saveLocationsGroups(locationsGroups);
        }
    }

    private void processEachLocationsGroups(LocationsGroups locationsGroups) {
        List<LocationGroup> parentUpdatedLocationGroupList = new ArrayList();
        for (Iterator<LocationsGroups.ParentGroup> itParentGroup = locationsGroups.getParentGroups().iterator(); itParentGroup.hasNext();) {
            LocationsGroups.ParentGroup parentGroup = itParentGroup.next();
            for (Iterator<LocationsGroups.ParentGroup.Group> itGroups = parentGroup.getGroups().iterator(); itGroups.hasNext();) {
                LocationsGroups.ParentGroup.Group group = itGroups.next();
                LocationGroup masterGroup = this.locationGroupMasterRepository.findOne(group.getGroupId());
                if (masterGroup == null) {
                    group.setName("Not available");
                } else if (masterGroup.getParentGroupId() == parentGroup.getParentGroupId()) {
                    group.setName(masterGroup.getGroupName());
                } else {
                    parentUpdatedLocationGroupList.add(masterGroup);
                    itGroups.remove();
                }
            }
            if (CollectionUtils.isEmpty(parentGroup.getGroups())) {
                itParentGroup.remove();
            }
        }
        if (CollectionUtils.isNotEmpty(parentUpdatedLocationGroupList)) {
            for (LocationGroup parentUpdatedLocationGroup : parentUpdatedLocationGroupList) {
                LocationsGroups.ParentGroup matchingLocationGroup = locationsGroups.getParentGroups().stream()
                        .filter(parentGroup -> parentUpdatedLocationGroup.getParentGroupId() == parentGroup.getParentGroupId())
                        .findFirst().orElse(null);
                if (matchingLocationGroup == null) {
                    matchingLocationGroup = new LocationsGroups.ParentGroup();
                    matchingLocationGroup.setParentGroupId(parentUpdatedLocationGroup.getParentGroupId());
                    matchingLocationGroup.setGroups(new ArrayList());
                }
                LocationsGroups.ParentGroup.Group newGroup = new LocationsGroups.ParentGroup.Group();
                newGroup.setGroupId(parentUpdatedLocationGroup.getLocationGroupId());
                newGroup.setName(parentUpdatedLocationGroup.getGroupName());
                matchingLocationGroup.getGroups().add(newGroup);
            }
        }
    }

    private void saveLocationsGroups(LocationsGroups locationsGroups) {
        LocationsGroups existingLocationsGroups = locationsGroupsRepository.findOne(locationsGroups.getId());
        if (existingLocationsGroups != null) {
            if (CollectionUtils.isEmpty(existingLocationsGroups.getDeletedParentGroups())) {
                for (LocationsGroups.ParentGroup currentParentGroup : locationsGroups.getParentGroups()) {
                    updateExistingLocationsParentGroups(existingLocationsGroups, currentParentGroup);
                }
            } else {
                compareDeletedParentGroupsAndProcess(existingLocationsGroups, locationsGroups);
            }
            if (CollectionUtils.isEmpty(existingLocationsGroups.getOffsets())) {
                locationsGroups.setOffsets(new ArrayList());
            } else {
                locationsGroups.setOffsets(existingLocationsGroups.getOffsets());
            }
            locationsGroups.getOffsets().add(MDC.get(LocationGroupsExtractor.MDC_KEY_OFFSET));
            locationsGroups.setParentGroups(existingLocationsGroups.getParentGroups());
            locationsGroups.setDeletedParentGroups(existingLocationsGroups.getDeletedParentGroups());
        }
        locationsGroupsRepository.save(locationsGroups);
    }

    private void compareDeletedParentGroupsAndProcess(LocationsGroups existingLocationsGroups, LocationsGroups locationsGroups) {
        for (LocationsGroups.ParentGroup currentParentGroup : locationsGroups.getParentGroups()) {
            LocationsGroups.ParentGroup existingMatchingDeletedParentGroup = existingLocationsGroups.getDeletedParentGroups().stream().filter(
                    deletedParentGroup -> currentParentGroup.getParentGroupId().equals(deletedParentGroup.getParentGroupId())).findAny().orElse(null);
            if (existingMatchingDeletedParentGroup == null) {
                updateExistingLocationsParentGroups(existingLocationsGroups, currentParentGroup);
            } else {
                compareMatchingDeletedParentGroupsAndProcess(existingLocationsGroups, currentParentGroup, existingMatchingDeletedParentGroup);
            }
        }
    }

    private void compareMatchingDeletedParentGroupsAndProcess(LocationsGroups existingLocationsGroups, LocationsGroups.ParentGroup currentParentGroup, LocationsGroups.ParentGroup existingMatchingDeletedParentGroup) {
        List<LocationsGroups.ParentGroup.Group> persistableGroupList = new ArrayList<>();
        for (LocationsGroups.ParentGroup.Group currentGroup : currentParentGroup.getGroups()) {
            LocationsGroups.ParentGroup.Group existingMatchingDeletedGroup = existingMatchingDeletedParentGroup.getGroups().stream().filter(
                    deletedGroup -> currentGroup.getGroupId().equals(deletedGroup.getGroupId())).findAny().orElse(null);
            if (existingMatchingDeletedGroup == null) {
                persistableGroupList.add(currentGroup);
            } else {
                existingMatchingDeletedParentGroup.getGroups().remove(existingMatchingDeletedGroup);
            }
        }
        if (CollectionUtils.isNotEmpty(persistableGroupList)) {
            currentParentGroup.setGroups(persistableGroupList);
            updateExistingLocationsParentGroups(existingLocationsGroups, currentParentGroup);
        }
    }

    private void updateExistingLocationsParentGroups(LocationsGroups existingLocationsGroups, LocationsGroups.ParentGroup currentParentGroup) {
        LocationsGroups.ParentGroup existingMatchingParentGroup = existingLocationsGroups.getParentGroups().stream().filter(
                parentGroup -> currentParentGroup.getParentGroupId().equals(parentGroup.getParentGroupId())).findAny().orElse(null);
        if (existingMatchingParentGroup == null) {
            existingLocationsGroups.getParentGroups().add(currentParentGroup);
        } else {
            existingMatchingParentGroup.getGroups().addAll(currentParentGroup.getGroups());
        }

    }


    private void processLocationGroupMaster(List<LocationGroup> locationGroupMasterMainList) {
        for (LocationGroup locationGroup : locationGroupMasterMainList) {
            MDC.put(MDC_KEY_LOCATION_GROUP_ID, locationGroup.getLocationGroupId());
            logger.info("Processing the Location group Info.");
            LocationGroup existingLocationGroup = locationGroupMasterRepository.findOne(locationGroup.getLocationGroupId());
            if (existingLocationGroup == null) {
                logger.info("Location group does not exist yet with id " + locationGroup.getLocationGroupId());
                locationGroupMasterRepository.save(locationGroup);
                logger.info("Location group saved successfully");
            } else {
                logger.info("Location group already exist.");
                Instant newTimestamp = locationGroup.getLastUpdatedSource();
                Instant existingTimestamp = existingLocationGroup.getLastUpdatedSource();
                if (isMoreRecentOrSameAsExisting(newTimestamp, existingTimestamp)) {
                    locationGroupMasterRepository.save(locationGroup);
                    logger.info("Location group updated successfully");
                } else {
                    logger.info("Location group is not the most recent. Ignoring. Existing time stamp " + existingTimestamp + " and recent time stamp"  + newTimestamp);
                }
            }
        }
    }


    private boolean isMoreRecentOrSameAsExisting(Instant newTimestamp, Instant existingTimestamp) {
        if (existingTimestamp == null) {
            logger.warn("No last updated timestamp was found for existing doc.");
            return true;
        }
        if (newTimestamp == null) {
            logger.warn("No last updated timestamp was found for new doc.");
            return false;
        }
        int cmp = newTimestamp.compareTo(existingTimestamp);
        if (cmp == 0 ) {
            logger.info("Duplicate message. Overwriting.");
        }
        return cmp >= 0;
    }

}
