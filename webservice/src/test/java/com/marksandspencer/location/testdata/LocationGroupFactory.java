package com.marksandspencer.location.testdata;


import com.marksandspencer.location.domain.LocationGroup;
import com.marksandspencer.location.domain.group.enums.ParentGroupID;
import com.marksandspencer.location.domain.group.enums.ParentGroupName;

import java.util.Collections;

public class LocationGroupFactory {

    public static LocationGroup getLocationGroup() {
        LocationGroup locationGroup = new LocationGroup();
        locationGroup.setLocationGroupId("0000000001874");
        LocationGroup.ParentGroup parentGroup = new LocationGroup.ParentGroup();
        locationGroup.setParentGroups(Collections.singletonList(parentGroup));
        parentGroup.setParentGroupId(ParentGroupID.ZFIDIV);
        parentGroup.setName(ParentGroupName.FINANCE_DIVISION);
        LocationGroup.Group group = new LocationGroup.Group();
        parentGroup.setGroups(Collections.singletonList(group));
        group.setGroupId("ZNYORK");
        group.setName("EN");
        return locationGroup;
    }
}