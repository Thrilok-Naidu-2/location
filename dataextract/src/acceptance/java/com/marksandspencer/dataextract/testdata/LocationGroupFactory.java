package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.LocationGroup;
import com.marksandspencer.dataextract.domain.LocationGroupMaster;
import com.marksandspencer.dataextract.domain.group.enums.ParentGroupID;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class LocationGroupFactory {

    LocationGroupFactory() {
    }

    public static List<LocationGroup> getLocationGroups() {
        List<LocationGroup> locationGroups = new ArrayList<>(1);
        LocationGroup locationGroup = new LocationGroup();
        locationGroups.add(locationGroup);
        locationGroup.setLocationId("5012068007704");
        LocationGroup.ParentGroup parentGroup = new LocationGroup.ParentGroup();
        locationGroup.setParentGroups(Collections.singletonList(parentGroup));
        parentGroup.setParentGroupId(ParentGroupID.ZFDPE);
        parentGroup.setName(ParentGroupID.ZFDPE.getParentGroupName());

        List<LocationGroup.Group> groups = new ArrayList<>(2);
        parentGroup.setGroups(groups);

        LocationGroup.Group group1 = new LocationGroup.Group();
        group1.setGroupId("ZNYORK");
        group1.setName("WINE MONTH 2");
        groups.add(group1);

        LocationGroup.Group group2 = new LocationGroup.Group();
        group2.setGroupId("ZWOM1");
        group2.setName("WINE OF MONTH");
        groups.add(group2);

        return locationGroups;
    }

    public static List<LocationGroupMaster> getLocationGroupMaster() {

        LocationGroupMaster groupMaster1 = new LocationGroupMaster();
        groupMaster1.setLocationGroupId("ZAMB1");
        groupMaster1.setParentGroupId(ParentGroupID.ZFDPE);
        groupMaster1.setGroupName("AMBIENT END 1");

        LocationGroupMaster groupMaster2 = new LocationGroupMaster();
        groupMaster2.setLocationGroupId("ZARE0067");
        groupMaster2.setParentGroupId(ParentGroupID.ZGMARE);
        groupMaster2.setGroupName("MERSEYSIDE, CHESHIRE & NORTH");

        return Arrays.asList(groupMaster1, groupMaster2);
    }

}
