package com.marksandspencer.extractor.factory.events;

import com.marksandspencer.extractor.domain.Id;
import com.marksandspencer.extractor.domain.kafka.LocationTimes;
import com.marksandspencer.extractor.domain.kafka.RawLocationTimesEvent;
import com.marksandspencer.extractor.factory.LocationTimesFactory;


public class LocationTimesInputEventFactory {

    private static final String ID = "826099133B000000022B022C0100296E5A1004D3A1FAD931F04156B369C2B024707832463C5F6964003C35303132303638303037383636000004";

    LocationTimesInputEventFactory() {
    }

    public static RawLocationTimesEvent buildInputEvent() {

        LocationTimes locationTimes = LocationTimesFactory.getFullDocument();
        RawLocationTimesEvent rawLocationTimesEvent = new RawLocationTimesEvent();

        Id id = new Id();
        id.setData(ID);

        rawLocationTimesEvent.setId(id);
        rawLocationTimesEvent.setLocationTimes(locationTimes);

        return rawLocationTimesEvent;
    }

}
