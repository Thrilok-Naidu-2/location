package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.GlnLocationGroups;
import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.domain.wrappers.UpdateParseResultsWrapper;
import com.marksandspencer.extractor.kafka.LocationGroupsExtractor;
import com.marksandspencer.extractor.repository.LocationGroupRepository;
import com.marksandspencer.extractor.repository.GlnLocationGroupsRepository;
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

    private LocationGroupRepository locationGroupRepository;

    private GlnLocationGroupsRepository glnLocationGroupsRepository;

    @Autowired
    public LocationGroupCreateUpdateHandler(LocationGroupRepository locationGroupRepository, GlnLocationGroupsRepository glnLocationGroupsRepository) {
        this.locationGroupRepository = locationGroupRepository;
        this.glnLocationGroupsRepository = glnLocationGroupsRepository;
    }


    public void processLocationGroupList(UpdateParseResultsWrapper parseResultsWrapper) {
        List<LocationGroup> locationGroupMasterMainList = parseResultsWrapper.getLocationGroupList();
        List<GlnLocationGroups> glnLocationGroupsMainList = parseResultsWrapper.getGlnLocationGroupsList();
        if (CollectionUtils.isNotEmpty(locationGroupMasterMainList) && CollectionUtils.isNotEmpty(glnLocationGroupsMainList)) {
            processLocationGroupMaster(locationGroupMasterMainList);
            processLocationsGroupsList(glnLocationGroupsMainList);
        } else if (CollectionUtils.isEmpty(locationGroupMasterMainList)) {
            processLocationsGroupsList(glnLocationGroupsMainList);
        } else if (CollectionUtils.isEmpty(glnLocationGroupsMainList)) {
            processLocationGroupMaster(locationGroupMasterMainList);
            refreshLocationsGroupsList(locationGroupMasterMainList.get(0).getLastUpdatedSource());
        }
    }

    private void refreshLocationsGroupsList(Instant locationGroupMasterTimeStamp) {
        List<GlnLocationGroups> glnLocationGroupsList = this.glnLocationGroupsRepository.findAll();
        for (GlnLocationGroups glnLocationGroups : glnLocationGroupsList) {
            if (isMoreRecentOrSameAsExisting(locationGroupMasterTimeStamp, glnLocationGroups.getLastUpdatedSource())) {
                processEachLocationsGroups(glnLocationGroups);
                glnLocationGroupsRepository.save(glnLocationGroups);
            } else {
                logger.info("Location's groups are more recent than location group master. So ignoring");
            }

        }
    }

    private void processLocationsGroupsList(List<GlnLocationGroups> glnLocationGroupsMainList) {
        for (GlnLocationGroups glnLocationGroups : glnLocationGroupsMainList) {
            processEachLocationsGroups(glnLocationGroups);
            saveLocationsGroups(glnLocationGroups);
        }
    }

    private void processEachLocationsGroups(GlnLocationGroups glnLocationGroups) {
        List<LocationGroup> parentUpdatedLocationGroupList = new ArrayList();
        for (Iterator<GlnLocationGroups.ParentGroup> itParentGroup = glnLocationGroups.getParentGroups().iterator(); itParentGroup.hasNext();) {
            GlnLocationGroups.ParentGroup parentGroup = itParentGroup.next();
            for (Iterator<GlnLocationGroups.ParentGroup.Group> itGroups = parentGroup.getGroups().iterator(); itGroups.hasNext();) {
                GlnLocationGroups.ParentGroup.Group group = itGroups.next();
                LocationGroup masterGroup = this.locationGroupRepository.findOne(group.getGroupId());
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
                GlnLocationGroups.ParentGroup matchingLocationGroup = glnLocationGroups.getParentGroups().stream()
                        .filter(parentGroup -> parentUpdatedLocationGroup.getParentGroupId() == parentGroup.getParentGroupId())
                        .findFirst().orElse(null);
                if (matchingLocationGroup == null) {
                    matchingLocationGroup = new GlnLocationGroups.ParentGroup();
                    matchingLocationGroup.setParentGroupId(parentUpdatedLocationGroup.getParentGroupId());
                    matchingLocationGroup.setGroups(new ArrayList());
                }
                GlnLocationGroups.ParentGroup.Group newGroup = new GlnLocationGroups.ParentGroup.Group();
                newGroup.setGroupId(parentUpdatedLocationGroup.getLocationGroupId());
                newGroup.setName(parentUpdatedLocationGroup.getGroupName());
                matchingLocationGroup.getGroups().add(newGroup);
            }
        }
    }

    private void saveLocationsGroups(GlnLocationGroups glnLocationGroups) {
        GlnLocationGroups existingGlnLocationGroups = glnLocationGroupsRepository.findOne(glnLocationGroups.getId());
        if (existingGlnLocationGroups != null) {
            if (CollectionUtils.isEmpty(existingGlnLocationGroups.getDeletedParentGroups())) {
                for (GlnLocationGroups.ParentGroup currentParentGroup : glnLocationGroups.getParentGroups()) {
                    updateExistingLocationsParentGroups(existingGlnLocationGroups, currentParentGroup);
                }
            } else {
                compareDeletedParentGroupsAndProcess(existingGlnLocationGroups, glnLocationGroups);
            }
            if (CollectionUtils.isEmpty(existingGlnLocationGroups.getOffsets())) {
                glnLocationGroups.setOffsets(new ArrayList());
            } else {
                glnLocationGroups.setOffsets(existingGlnLocationGroups.getOffsets());
            }
            glnLocationGroups.getOffsets().add(MDC.get(LocationGroupsExtractor.MDC_KEY_OFFSET));
            glnLocationGroups.setParentGroups(existingGlnLocationGroups.getParentGroups());
            glnLocationGroups.setDeletedParentGroups(existingGlnLocationGroups.getDeletedParentGroups());
        }
        glnLocationGroupsRepository.save(glnLocationGroups);
    }

    private void compareDeletedParentGroupsAndProcess(GlnLocationGroups existingGlnLocationGroups, GlnLocationGroups glnLocationGroups) {
        for (GlnLocationGroups.ParentGroup currentParentGroup : glnLocationGroups.getParentGroups()) {
            GlnLocationGroups.ParentGroup existingMatchingDeletedParentGroup = existingGlnLocationGroups.getDeletedParentGroups().stream().filter(
                    deletedParentGroup -> currentParentGroup.getParentGroupId().equals(deletedParentGroup.getParentGroupId())).findAny().orElse(null);
            if (existingMatchingDeletedParentGroup == null) {
                updateExistingLocationsParentGroups(existingGlnLocationGroups, currentParentGroup);
            } else {
                compareMatchingDeletedParentGroupsAndProcess(existingGlnLocationGroups, currentParentGroup, existingMatchingDeletedParentGroup);
            }
        }
    }

    private void compareMatchingDeletedParentGroupsAndProcess(GlnLocationGroups existingGlnLocationGroups, GlnLocationGroups.ParentGroup currentParentGroup, GlnLocationGroups.ParentGroup existingMatchingDeletedParentGroup) {
        List<GlnLocationGroups.ParentGroup.Group> persistableGroupList = new ArrayList<>();
        for (GlnLocationGroups.ParentGroup.Group currentGroup : currentParentGroup.getGroups()) {
            GlnLocationGroups.ParentGroup.Group existingMatchingDeletedGroup = existingMatchingDeletedParentGroup.getGroups().stream().filter(
                    deletedGroup -> currentGroup.getGroupId().equals(deletedGroup.getGroupId())).findAny().orElse(null);
            if (existingMatchingDeletedGroup == null) {
                persistableGroupList.add(currentGroup);
            } else {
                existingMatchingDeletedParentGroup.getGroups().remove(existingMatchingDeletedGroup);
            }
        }
        if (CollectionUtils.isNotEmpty(persistableGroupList)) {
            currentParentGroup.setGroups(persistableGroupList);
            updateExistingLocationsParentGroups(existingGlnLocationGroups, currentParentGroup);
        }
    }

    private void updateExistingLocationsParentGroups(GlnLocationGroups existingGlnLocationGroups, GlnLocationGroups.ParentGroup currentParentGroup) {
        GlnLocationGroups.ParentGroup existingMatchingParentGroup = existingGlnLocationGroups.getParentGroups().stream().filter(
                parentGroup -> currentParentGroup.getParentGroupId().equals(parentGroup.getParentGroupId())).findAny().orElse(null);
        if (existingMatchingParentGroup == null) {
            existingGlnLocationGroups.getParentGroups().add(currentParentGroup);
        } else {
            existingMatchingParentGroup.getGroups().addAll(currentParentGroup.getGroups());
        }

    }


    private void processLocationGroupMaster(List<LocationGroup> locationGroupMasterMainList) {
        for (LocationGroup locationGroup : locationGroupMasterMainList) {
            MDC.put(MDC_KEY_LOCATION_GROUP_ID, locationGroup.getLocationGroupId());
            logger.info("Processing the Location group Info.");
            LocationGroup existingLocationGroup = locationGroupRepository.findOne(locationGroup.getLocationGroupId());
            if (existingLocationGroup == null) {
                logger.info("Location group does not exist yet with id " + locationGroup.getLocationGroupId());
                locationGroupRepository.save(locationGroup);
                logger.info("Location group saved successfully");
            } else {
                logger.info("Location group already exist.");
                Instant newTimestamp = locationGroup.getLastUpdatedSource();
                Instant existingTimestamp = existingLocationGroup.getLastUpdatedSource();
                if (isMoreRecentOrSameAsExisting(newTimestamp, existingTimestamp)) {
                    locationGroupRepository.save(locationGroup);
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
