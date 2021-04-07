package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.helper.location.DataReconciliationHelper;
import org.springframework.data.projection.ProjectionFactory;
import org.springframework.data.projection.SpelAwareProxyProjectionFactory;

import java.util.ArrayList;
import java.util.List;

public class LocationFactory {

    static ProjectionFactory factory = new SpelAwareProxyProjectionFactory();

    public static List<Location> getLocationIdWithSapCodeList() {

        List<Location> locationList = new ArrayList<>();
        Location location = new Location();
        location.setLocationId("5012068021786");
        location.setSapSiteCode("2178");
        locationList.add(location);

        location = new Location();
        location.setLocationId("5012068050311");
        location.setSapSiteCode("5031");
        locationList.add(location);

        location = new Location();
        location.setLocationId("5012068050312");
        locationList.add(location);

        return locationList;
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
