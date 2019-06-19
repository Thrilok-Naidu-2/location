package com.marksandspencer.location.testdata;


import com.marksandspencer.location.domain.location.times.ui.HourTypes;
import com.marksandspencer.location.domain.location.times.ui.CoreHours;
import com.marksandspencer.location.domain.location.times.ui.SpecialHours;
import com.marksandspencer.location.domain.location.times.ui.FacilitiesUI;
import com.marksandspencer.location.domain.location.times.ui.Service;
import com.marksandspencer.location.domain.location.times.ui.LocationTimesUI;


import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static java.util.Arrays.stream;

public class LocationTimesUIFactory {

    public static HourTypes hourTypes(String hourTypeId, String hourTypeName, CoreHours coreHours, SpecialHours specialHours) {
        return new HourTypes(hourTypeId, hourTypeName, asNoNullsList(coreHours), asNoNullsList(specialHours));
    }

    public static CoreHours coreHours(String day, String close, String open) {
        return new CoreHours(day, close, open);
    }

    public static SpecialHours specialHours(String name, String description, String state, String date, String openTime, String closeTime) {
        return new SpecialHours(name, description, state, date, openTime, closeTime);

    }

    public static FacilitiesUI facilities(String facilityId, String facilityName) {
        return new FacilitiesUI(facilityId, facilityName);

    }

    public static Service services(String serviceId, String serviceName) {
        return new Service(serviceId, serviceName);

    }

    private static <T> List<T> asNoNullsList(T... elements) {
        if (elements == null) {
            return null;
        }

        List<T> list = stream(elements).filter(Objects::nonNull).collect(Collectors.toList());

        return list.size() != 0 ? list : null;
    }

    public static LocationTimesUI locationTimesUI(String locationId, String sapSiteCode, String locationname, FacilitiesUI facilities, Service services, HourTypes hourTypes) {
        return new LocationTimesUI(locationId, sapSiteCode, locationname, asNoNullsList(facilities), asNoNullsList(services), asNoNullsList(hourTypes));
    }




}