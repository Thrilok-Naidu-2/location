package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.LocationGroup;
import com.marksandspencer.extractor.domain.kafka.RawLocationGroupsEvent;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LocationGroupsHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @Autowired
    private EventCreationHandler eventCreationHandler;


    protected void processLocationGroups(final RawLocationGroupsEvent rawLocationGroupsEvent) {

        LocationGroup locationGroup = mapGlnLocationGroups(rawLocationGroupsEvent.getGlnLocationGroups());

        eventCreationHandler.process(rawLocationGroupsEvent, locationGroup);

    }

    public EventCreationHandler getEventCreationHandler() {
        return eventCreationHandler;
    }

    public void setEventCreationHandler(final EventCreationHandler eventCreationHandler) {
        this.eventCreationHandler = eventCreationHandler;
    }


    public LocationGroup mapGlnLocationGroups(com.marksandspencer.extractor.domain.kafka.GlnLocationGroups fullDocument) {

        LocationGroup locationGroup = new LocationGroup();

        if (fullDocument != null) {

            locationGroup.setLocationId(fullDocument.getId());

            locationGroup.setParentGroups(fullDocument.getParentGroups());

        }
        return locationGroup;
    }

}

