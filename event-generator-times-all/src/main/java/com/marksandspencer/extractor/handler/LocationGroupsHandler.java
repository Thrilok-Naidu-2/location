package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.LocationTimes;


import com.marksandspencer.extractor.domain.kafka.RawLocationTimesEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LocationGroupsHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @Autowired
    private EventCreationHandler eventCreationHandler;


    protected void processLocationGroups(final RawLocationTimesEvent rawLocationTimesEvent) {

        LocationTimes locationTimes = mapLocationTimes(rawLocationTimesEvent.getLocationTimes());

        eventCreationHandler.process(rawLocationTimesEvent, locationTimes);

    }

    public EventCreationHandler getEventCreationHandler() {
        return eventCreationHandler;
    }

    public void setEventCreationHandler(final EventCreationHandler eventCreationHandler) {
        this.eventCreationHandler = eventCreationHandler;
    }


    public LocationTimes mapLocationTimes(com.marksandspencer.extractor.domain.kafka.LocationTimes fullDocument) {

        LocationTimes locationTimes = new LocationTimes();

        if (fullDocument != null) {

            locationTimes.setLocationId(fullDocument.getLocationId());

            locationTimes.setTradingHours(fullDocument.getTradingHours());

        }
        return locationTimes;
    }

}

