package factory;


import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;

public class LocationGroupsMetaDataFactory {

    LocationGroupsMetaDataFactory() {
    }

    public static LocationGroupsMetaData getClsmas03MetaData() {

        LocationGroupsMetaData locationGroupsMetaData = createLocationGroupsMetaData("0000002637544151");
        locationGroupsMetaData.setIdocType("CLSMAS03");
        locationGroupsMetaData.setOffSet(Arrays.asList("1000"));
        locationGroupsMetaData.setGroupNameDescription(Arrays.asList("ZINT046-SFH"));
        return locationGroupsMetaData;
    }

    public static LocationGroupsMetaData getClfmas01MetaData() {

        LocationGroupsMetaData locationGroupsMetaData = createLocationGroupsMetaData("0000002661880509");
        locationGroupsMetaData.setIdocType("CLFMAS01");
        locationGroupsMetaData.setOffSet(Arrays.asList("1001"));
        locationGroupsMetaData.setSiteId(Arrays.asList("1055"));
        return locationGroupsMetaData;
    }


    public static LocationGroupsMetaData getClsmas03MetaDataMissingClass() {

        LocationGroupsMetaData locationGroupsMetaData = createLocationGroupsMetaData("0000002637544151");
        locationGroupsMetaData.setIdocType("CLSMAS03");
        locationGroupsMetaData.setOffSet(Arrays.asList("1000"));
        return locationGroupsMetaData;
    }


    public static LocationGroupsMetaData getClfmas03MetaDataMissingSite() {

        LocationGroupsMetaData locationGroupsMetaData = createLocationGroupsMetaData("0000002661880509");
        locationGroupsMetaData.setIdocType("CLFMAS01");
        locationGroupsMetaData.setOffSet(Arrays.asList("1001"));
        return locationGroupsMetaData;
    }


    public static LocationGroupsMetaData createLocationGroupsMetaData(String id) {

        LocationGroupsMetaData locationGroupsMetaData = new LocationGroupsMetaData();
        locationGroupsMetaData.setId(id);
        LocalDateTime localDateTime = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").parse("20191121160014", LocalDateTime::from);
        Instant timeStamp = localDateTime.toInstant(ZoneOffset.UTC);
        locationGroupsMetaData.setCreatedTimeStamp(timeStamp);
        return locationGroupsMetaData;

    }

}
