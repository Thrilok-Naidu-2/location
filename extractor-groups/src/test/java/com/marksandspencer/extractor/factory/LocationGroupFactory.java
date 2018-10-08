package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.GlnLocationGroups;
import com.marksandspencer.extractor.domain.persistence.LocationGroup;
import com.marksandspencer.extractor.domain.common.ParentGroupType;
import com.marksandspencer.extractor.domain.wrappers.DeleteParseResultsWrapper;
import com.marksandspencer.extractor.domain.wrappers.UpdateParseResultsWrapper;
import com.marksandspencer.utils.middleware.domain.GlnToSapSiteCodeCache;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


public class LocationGroupFactory {

    public static UpdateParseResultsWrapper createUpdateParseResultsWrapperWithBothLists() {
        UpdateParseResultsWrapper parseResultsWrapper = new UpdateParseResultsWrapper();
        createUpdateParseResultsWrapperWithLocationGroupMasterList(parseResultsWrapper);
        createUpdateParseResultsWrapperWithLocationsGroupsList(parseResultsWrapper);
        return  parseResultsWrapper;
    }

    public static UpdateParseResultsWrapper createUpdateParseResultsWrapperWithLocationGroupMasterList(UpdateParseResultsWrapper parseResultsWrapper) {
        LocationGroup locationGroup = new LocationGroup();
        locationGroup.setMessageId("22ec41ee52101ed88fc827c620ad0113");
        locationGroup.setLastUpdatedSource(Instant.parse("2017-12-03T10:15:30.00Z"));
        locationGroup.setLastUpdated(Instant.parse("2017-12-03T10:15:30.00Z"));
        locationGroup.setParentGroupId(ParentGroupType.ZFDCS);
        locationGroup.setGroupName("Name_Of_ZFDCS_007_IN_LGM");
        locationGroup.setLocationGroupId("ZFDCS_007");
        parseResultsWrapper.getLocationGroupList().add(locationGroup);
        return  parseResultsWrapper;
    }

    public static UpdateParseResultsWrapper createUpdateParseResultsWrapperWithLocationsGroupsList(UpdateParseResultsWrapper parseResultsWrapper) {
        GlnLocationGroups glnLocationGroups = new GlnLocationGroups();
        glnLocationGroups.setMessageId("22ec41ee52101ed88fc827ccd51c8113");
        glnLocationGroups.setLastUpdatedSource(Instant.parse("2017-12-03T10:15:30.00Z"));
        glnLocationGroups.setLastUpdated(Instant.parse("2017-12-03T10:15:30.00Z"));
        glnLocationGroups.setId("0235");
        glnLocationGroups.setOffsets(new ArrayList<>());
        glnLocationGroups.getOffsets().add("111");
        List<GlnLocationGroups.ParentGroup> parentGroupList = new ArrayList(1);
        GlnLocationGroups.ParentGroup parentGroup = new GlnLocationGroups.ParentGroup();
        parentGroup.setParentGroupId(ParentGroupType.ZFDCS);
        List<GlnLocationGroups.ParentGroup.Group> groupList = new ArrayList<>(1);
        GlnLocationGroups.ParentGroup.Group group = new GlnLocationGroups.ParentGroup.Group();
        group.setGroupId("0235_ZFDCS_007");
        group.setName("Name_Of_0235_ZFDCS_007_IN_LG");
        groupList.add(group);
        parentGroup.setGroups(groupList);
        parentGroupList.add(parentGroup);
        glnLocationGroups.setParentGroups(parentGroupList);
        parseResultsWrapper.getGlnLocationGroupsList().add(glnLocationGroups);
        return  parseResultsWrapper;
    }

    public static DeleteParseResultsWrapper getDeleteParseResultsWrapperWithLocationGroupAndLocationIdsToDelte() {
        DeleteParseResultsWrapper wrapper = new DeleteParseResultsWrapper();
        wrapper.getLocationGroupMasterIdList().add("ZSIR");
        wrapper.getLocationIdParentGroupMap().put("0000000001904", null);
        return wrapper;
    }

    public static DeleteParseResultsWrapper getDeleteParseResultsWrapperWithInvalidLocationId() {
        DeleteParseResultsWrapper wrapper = new DeleteParseResultsWrapper();
        wrapper.getLocationIdParentGroupMap().put("904",  null);
        return wrapper;
    }

    public static List<GlnToSapSiteCodeCache> getGlnToSapSiteCodeCacheEntry() {
        List<GlnToSapSiteCodeCache> cacheList = new ArrayList(1);
        GlnToSapSiteCodeCache cache = new GlnToSapSiteCodeCache();
        cache.setId("5012068019042");
        cache.setValue("1904");
        cacheList.add(cache);
        return cacheList;
    }

}
