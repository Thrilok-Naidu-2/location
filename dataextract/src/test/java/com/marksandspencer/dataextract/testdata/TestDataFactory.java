package com.marksandspencer.dataextract.testdata;


import com.marksandspencer.dataextract.domain.LocationGroupInfo;
import com.marksandspencer.dataextract.domain.group.enums.ParentGroupID;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static java.util.Arrays.asList;

public class TestDataFactory {

    public static List<TestData> buildTestDataAsList() {
        TestData testData1 = new TestData("12345601", "1377", "TEST RETAIL PARK");
        TestData testData2 = new TestData("12345602", "1378", "TEST SIMPLY FOOD");
        return asList(testData1, testData2);
    }


    public static List<LocationGroupInfo.LocationGroup> getLocationGroupsWrapper() {
        LocationGroupInfo.LocationGroup locationGroup = new LocationGroupInfo.LocationGroup();
        locationGroup.setId("5012068007704");
        List<LocationGroupInfo.GroupId> groups = new ArrayList<>();
        locationGroup.setGroups(groups);

        LocationGroupInfo.GroupId group1 = new LocationGroupInfo.GroupId();
        groups.add(group1);
        group1.setGroupId("ZNYORK");
        group1.setParentGroupId(ParentGroupID.ZFDPE);

        LocationGroupInfo.GroupId group2 = new LocationGroupInfo.GroupId();
        groups.add(group2);
        group2.setGroupId("ZWOM1");
        group2.setParentGroupId(ParentGroupID.ZFDPE);

        return Collections.singletonList(locationGroup);
    }

    public static List<LocationGroupInfo.LocationGroupMaster> getLocationGroupMasterWrapper() {

        LocationGroupInfo.LocationGroupMaster master1 = new LocationGroupInfo.LocationGroupMaster();
        master1.setParentGroup(ParentGroupID.ZFDPE);

        LocationGroupInfo.Group group1 = new LocationGroupInfo.Group();
        group1.setGroupId("ZAMB1");
        group1.setName("AMBIENT END 1");
        master1.setGroups(Collections.singletonList(group1));

        LocationGroupInfo.LocationGroupMaster master2 = new LocationGroupInfo.LocationGroupMaster();
        master2.setParentGroup(ParentGroupID.ZGMARE);

        LocationGroupInfo.Group group2 = new LocationGroupInfo.Group();
        group2.setGroupId("ZARE0067");
        group2.setName("MERSEYSIDE, CHESHIRE & NORTH");
        master2.setGroups(Collections.singletonList(group2));

        return Arrays.asList(master1, master2);
    }

    public static LocationGroupInfo getLocationGroupInfo() {
        LocationGroupInfo locationGroupInfo = new LocationGroupInfo();
        locationGroupInfo.setLocations(getLocationGroupsWrapper());
        locationGroupInfo.setGroupRelationships(getLocationGroupMasterWrapper());
        return locationGroupInfo;
    }

}
