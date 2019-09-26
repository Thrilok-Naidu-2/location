package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.projection.LocationIdWithSapSiteCode;
import com.marksandspencer.helper.location.DataReconciliationHelper;
import org.springframework.data.projection.ProjectionFactory;
import org.springframework.data.projection.SpelAwareProxyProjectionFactory;

import java.util.ArrayList;
import java.util.List;

public class LocationFactory {

    static ProjectionFactory factory = new SpelAwareProxyProjectionFactory();

    public static List<LocationIdWithSapSiteCode> getLocationIdWithSapCodeList() {

        List<LocationIdWithSapSiteCode> locationIdWithSapSiteCodeList = new ArrayList<>();
        LocationIdWithSapSiteCode locationIdWithSapSiteCode = factory.createProjection(LocationIdWithSapSiteCode.class);
        locationIdWithSapSiteCode.setLocationId("5012068021786");
        locationIdWithSapSiteCode.setSapSiteCode("2178");
        locationIdWithSapSiteCodeList.add(locationIdWithSapSiteCode);

        locationIdWithSapSiteCode = factory.createProjection(LocationIdWithSapSiteCode.class);
        locationIdWithSapSiteCode.setLocationId("5012068050311");
        locationIdWithSapSiteCode.setSapSiteCode("5031");
        locationIdWithSapSiteCodeList.add(locationIdWithSapSiteCode);

        locationIdWithSapSiteCode = factory.createProjection(LocationIdWithSapSiteCode.class);
        locationIdWithSapSiteCode.setLocationId("5012068050312");
        locationIdWithSapSiteCodeList.add(locationIdWithSapSiteCode);

        return locationIdWithSapSiteCodeList;
    }

    public static Location buildExistingLocation() {
        Location location = new Location();
        location.setLocationId("5012068000361");
        location.setSapSiteCode("0036");
        location.setLastUpdated(DataReconciliationHelper.getInstantForDateTime("09.07.2018 09:00:00", "dd.MM.yyyy HH:mm:ss"));
        location.setLastUpdatedSource(DataReconciliationHelper.getInstantForDateTime("09.07.2018 09:00:00", "dd.MM.yyyy HH:mm:ss"));

        return location;

    }



}
