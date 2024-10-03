package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.ParentGroup;
import com.marksandspencer.extractor.domain.enums.ParentGroupID;
import com.marksandspencer.extractor.domain.kafka.GlnLocationGroups;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class LocationGroupsFactory {

    private static final String DEFAULT_LOCATION_ID = "5012068007865";

    private static final String IDOC = "0000001973169098";

    LocationGroupsFactory() {
    }

    public static com.marksandspencer.extractor.domain.event.LocationGroup getLocationGroup() {
        final com.marksandspencer.extractor.domain.event.LocationGroup locationGroup = new com.marksandspencer.extractor.domain.event.LocationGroup();
        locationGroup.setLocationId(DEFAULT_LOCATION_ID);

        ParentGroup parentGroup = new ParentGroup();
        ParentGroup.Group group = new ParentGroup.Group();

        parentGroup.setParentGroupId(ParentGroupID.ZFDCS);
        group.setGroupId("ZDIV24");
        group.setName("UK FRANCHISE");
        List<ParentGroup.Group> groupList = new ArrayList<>();
        groupList.add(group);
        parentGroup.setGroups(groupList);
        List<ParentGroup> parentGroupList = new ArrayList<>();
        parentGroupList.add(parentGroup);
        locationGroup.setParentGroups(parentGroupList);

        return locationGroup;
    }

    public static GlnLocationGroups getFullDocument() {

        final GlnLocationGroups glnLocationGroups = new GlnLocationGroups();
        glnLocationGroups.setId(DEFAULT_LOCATION_ID);
        glnLocationGroups.setIdocNumber(IDOC);

        ParentGroup parentGroup = new ParentGroup();
        ParentGroup.Group group = new ParentGroup.Group();

        parentGroup.setParentGroupId(ParentGroupID.ZFDCS);
        group.setGroupId("ZDIV24");
        group.setName("UK FRANCHISE");
        List<ParentGroup.Group> groupList = new ArrayList<>();
        groupList.add(group);
        parentGroup.setGroups(groupList);
        List<ParentGroup> parentGroupList = new ArrayList<>();
        parentGroupList.add(parentGroup);
        glnLocationGroups.setParentGroups(parentGroupList);

        return glnLocationGroups;
    }

}
