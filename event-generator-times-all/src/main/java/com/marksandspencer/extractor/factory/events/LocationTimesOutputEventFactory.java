package com.marksandspencer.extractor.factory.events;


import com.marksandspencer.extractor.domain.event.LocationTimes;
import com.marksandspencer.extractor.domain.event.LocationTimesEvent;
import com.marksandspencer.extractor.factory.LocationTimesFactory;

import java.time.Instant;

public class LocationTimesOutputEventFactory {

    private static final String SOURCE_PATH = "/api/locations/v1";

    private static final String GET_LOCATION_TIMES_PATH = "/api/locations/v1/times";

    private static final String CONTENT_TYPE = "application/json";

    private static final String IDOC = "AGO8LhELHa2NI3F7x7TgrYOYxOxR";

    private static final String ID = "826099133B000000022B022C0100296E5A1004D3A1FAD931F04156B369C2B024707832463C5F6964003C35303132303638303037383636000004";

    LocationTimesOutputEventFactory() {
    }

    public static LocationTimesEvent buildOutputEvent() {

        LocationTimes locationTimes = LocationTimesFactory.getLocationTimes();
        LocationTimesEvent locationTimesEvent = new LocationTimesEvent();
        locationTimesEvent.setData(locationTimes);
        locationTimesEvent.setDatacontenttype(CONTENT_TYPE);
        locationTimesEvent.setId(ID);
        locationTimesEvent.setIdoc(IDOC);
        locationTimesEvent.setSource(SOURCE_PATH);
        locationTimesEvent.setSpecversion("1.0");
        locationTimesEvent.setSubject(GET_LOCATION_TIMES_PATH + locationTimes.getLocationId());
        final Instant instant = Instant.parse("2021-01-20T10:57:02Z");
        locationTimesEvent.setTime(instant);
        locationTimesEvent.setType("enterpriseservices.locationtimes.all");
        return locationTimesEvent;
    }
}
