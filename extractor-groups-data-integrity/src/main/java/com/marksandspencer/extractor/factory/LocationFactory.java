package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LocationFactory {

    LocationFactory() {
    }

    static List<LocationGroupsMetaData> metaDataList;

    public static List<LocationGroupsMetaData> getClsmas03MetaDataList() {
        metaDataList = new ArrayList<>();
        metaDataList.add(createLocationGroupsMetaData("0000002637544151"));
        metaDataList.get(0).setIdocType("CLSMAS03");
        metaDataList.get(0).setGroupNameDescription(Arrays.asList("ZINT046-SFH"));
        LocalDateTime localDateTime = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").parse("20191121160014", LocalDateTime::from);
        Instant timeStamp = localDateTime.toInstant(ZoneOffset.UTC);
        metaDataList.get(0).setCreatedTimeStamp(timeStamp);
        return metaDataList;
    }

    public static List<LocationGroupsMetaData> getClfmas01MetaDataList() {
        metaDataList = new ArrayList<>();
        metaDataList.add(createLocationGroupsMetaData("0000002661880509"));
        metaDataList.get(0).setIdocType("CLFMAS01");
        metaDataList.get(0).setSiteId(Arrays.asList("1055"));
        LocalDateTime localDateTime = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").parse("20191121160014", LocalDateTime::from);
        Instant timeStamp = localDateTime.toInstant(ZoneOffset.UTC);
        metaDataList.get(0).setCreatedTimeStamp(timeStamp);
        return metaDataList;
    }


    public static LocationGroupsMetaData createLocationGroupsMetaData(String id) {
        LocationGroupsMetaData locationGroupsMetaData = new LocationGroupsMetaData();
        locationGroupsMetaData.setId(id);
        return locationGroupsMetaData;

    }

}
