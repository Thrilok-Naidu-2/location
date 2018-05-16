package com.marksandspencer.dataextract.testdata;

import com.marksandspencer.dataextract.domain.LocationGroup;
import com.marksandspencer.dataextract.domain.group.enums.ParentGroupID;
import com.marksandspencer.dataextract.domain.group.enums.ParentGroupName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LocationGroupFactory {
    public static List<LocationGroup> getLocationGroups() {
        List<LocationGroup> locationGroups = new ArrayList<>(2);
        LocationGroup locationGroup = new LocationGroup();
        locationGroups.add(locationGroup);
        locationGroup.setLocationGroupId("0000000001874");
        LocationGroup.ParentGroup parentGroup = new LocationGroup.ParentGroup();
        locationGroup.setParentGroups(Collections.singletonList(parentGroup));
        parentGroup.setParentGroupId(ParentGroupID.ZFIDIV);
        parentGroup.setName(ParentGroupName.FINANCE_DIVISION);
        LocationGroup.Group group = new LocationGroup.Group();
        parentGroup.setGroups(Collections.singletonList(group));
        group.setGroupId("ZNYORK");
        group.setName("EN");

        locationGroup = new LocationGroup();
        locationGroups.add(locationGroup);
        locationGroup.setLocationGroupId("0000000001875");
        parentGroup = new LocationGroup.ParentGroup();
        locationGroup.setParentGroups(Collections.singletonList(parentGroup));
        parentGroup.setParentGroupId(ParentGroupID.ZFIDIV);
        parentGroup.setName(ParentGroupName.FINANCE_DIVISION);
        group = new LocationGroup.Group();
        parentGroup.setGroups(Collections.singletonList(group));
        group.setGroupId("ZNYORK");
        group.setName("EN");


        return locationGroups;
    }

}
