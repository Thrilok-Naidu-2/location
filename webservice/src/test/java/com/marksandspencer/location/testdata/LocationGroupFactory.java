package com.marksandspencer.location.testdata;


import com.marksandspencer.location.domain.GroupEnums;
import com.marksandspencer.location.domain.LocationGroup;

import java.util.Collections;

public class LocationGroupFactory {

    public static LocationGroup getLocationGroup() {
        LocationGroup locationGroup = new LocationGroup();
        locationGroup.setLocationGroupId("0000000001874");
        LocationGroup.ParentGroup parentGroup = new LocationGroup.ParentGroup();
        locationGroup.setParentGroups(Collections.singletonList(parentGroup));
        parentGroup.setParentGroupId(GroupEnums.ParentGroupID.ZFIDIV);
        parentGroup.setName(GroupEnums.ParentGroupName.FINANCE_DIVISION);
        LocationGroup.Group group = new LocationGroup.Group();
        parentGroup.setGroups(Collections.singletonList(group));
        group.setGroupId("ZNYORK");
        group.setName("EN");
        return locationGroup;
    }
}