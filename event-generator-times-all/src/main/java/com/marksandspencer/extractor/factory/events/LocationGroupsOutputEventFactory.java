//package com.marksandspencer.extractor.factory.events;
//
//import com.marksandspencer.extractor.domain.event.LocationGroup;
//import com.marksandspencer.extractor.domain.event.LocationGroupsEvent;
//import com.marksandspencer.extractor.factory.LocationGroupsFactory;
//
//import java.time.Instant;
//
//public class LocationGroupsOutputEventFactory {
//
//    private static final String SOURCE_PATH = "/api/locations/v1";
//
//    private static final String GET_LOCATION_GROUPS_PATH = "/api/locations/v1/locationgroup/";
//
//    private static final String CONTENT_TYPE = "application/json";
//
//    private static final String IDOC = "0000001973169098";
//
//    private static final String ID = "826099133B000000022B022C0100296E5A1004D3A1FAD931F04156B369C2B024707832463C5F6964003C35303132303638303037383636000004";
//
//    public static LocationGroupsEvent buildOutputEvent() {
//
//        LocationGroup locationGroup = LocationGroupsFactory.getLocationGroup();
//        LocationGroupsEvent locationGroupsEvent = new LocationGroupsEvent();
//        locationGroupsEvent.setData(locationGroup);
//        locationGroupsEvent.setDatacontenttype(CONTENT_TYPE);
//        locationGroupsEvent.setId(ID);
//        locationGroupsEvent.setIdoc(IDOC);
//        locationGroupsEvent.setSource(SOURCE_PATH);
//        locationGroupsEvent.setSpecversion("1.0");
//        locationGroupsEvent.setSubject(GET_LOCATION_GROUPS_PATH + locationGroup.getLocationId());
//        final Instant instant = Instant.parse("2021-01-20T10:57:02Z");
//        locationGroupsEvent.setTime(instant);
//        locationGroupsEvent.setType("enterpriseservices.locationgroups.all");
//        return locationGroupsEvent;
//    }
//}
