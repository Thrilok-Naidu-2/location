//package com.marksandspencer.extractor.factory.events;
//
//import com.marksandspencer.extractor.domain.Id;
//
//import com.marksandspencer.extractor.domain.kafka.GlnLocationGroups;
//import com.marksandspencer.extractor.domain.kafka.RawLocationGroupsEvent;
//
//import com.marksandspencer.extractor.factory.LocationGroupsFactory;
//
//
//public class LocationGroupsInputEventFactory {
//
//    private static final String ID = "826099133B000000022B022C0100296E5A1004D3A1FAD931F04156B369C2B024707832463C5F6964003C35303132303638303037383636000004";
//
//
//    public static RawLocationGroupsEvent buildInputEvent() {
//
//
//        GlnLocationGroups glnLocationGroups = LocationGroupsFactory.getFullDocument();
//        RawLocationGroupsEvent rawLocationGroupsEvent = new RawLocationGroupsEvent();
//
//        Id id = new Id();
//        id.setData(ID);
//
//        rawLocationGroupsEvent.setId(id);
//        rawLocationGroupsEvent.setGlnLocationGroups(glnLocationGroups);
//
//        return rawLocationGroupsEvent;
//    }
//
//}
