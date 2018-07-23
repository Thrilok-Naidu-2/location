package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.wrappers.DeleteParseResultsWrapper;
import com.marksandspencer.extractor.parser.I0006MessageDeletionParser;
import com.marksandspencer.extractor.repository.LocationGroupMasterRepository;
import com.marksandspencer.extractor.repository.LocationsGroupsRepository;
import com.marksandspencer.utils.middleware.cache.CacheLoader;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;


@Component
public class LocationGroupDeletionHandler {

    public static final String LOGGING_FIELD_DELETIONIDS = "deletionIds";

    Logger logger = LoggerFactory.getLogger(getClass());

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
        List<String> locationIdList = parseResultWrapper.getLocationIdList();
        locationIdList.forEach(this::deleteLocationsGroups);
        locationGroupIdList.forEach(this::deleteLocationGroupMaster);

    }

    private void deleteLocationsGroups(String id) {
        int sapSiteCodeLength = StringUtils.length(id);
        if (sapSiteCodeLength < 4) {
            return;
        }
        final String sapSiteCode = StringUtils.substring(id,  - 4);
        try {
            GlnToSapSiteCodeCache cache = cacheLoader.getGlnToSapSiteCodeCacheList().stream()
                    .filter(glnToSapSiteCode -> glnToSapSiteCode.getValue().equals(sapSiteCode)).findFirst().orElse(null);
            if (cache != null) {
                locationsGroupsRepository.delete(cache.getId());
            }
        } catch (Exception e) {
            logger.error("Deletion of groups for location with ID: " + id + " failed", e);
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
