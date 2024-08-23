package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LocationGroupsMetaDataFactory {

    static List<LocationGroupsMetaData> metaDataList;

    public static List<LocationGroupsMetaData> getClsmas03MetaDataList() {
        metaDataList = new ArrayList<>();
        metaDataList.add(createLocationGroupsMetaData("0000001260978881"));
        metaDataList.get(0).setiDocType("CLSMAS03");
        metaDataList.get(0).setGroupNameDescription(Arrays.asList("ZSIR-SSPIreland_7135"));
        return metaDataList;
    }

    public static List<LocationGroupsMetaData> getClfmas01MetaDataList() {
        metaDataList = new ArrayList<>();
        metaDataList.add(createLocationGroupsMetaData("0000001972214663"));
        metaDataList.get(0).setiDocType("CLFMAS01");
        metaDataList.get(0).setSiteId(Arrays.asList("0000000763"));
        return metaDataList;
    }


    public static LocationGroupsMetaData createLocationGroupsMetaData(String id) {
        LocationGroupsMetaData locationGroupsMetaData = new LocationGroupsMetaData();
        locationGroupsMetaData.setId(id);

        return locationGroupsMetaData;

    }
}
