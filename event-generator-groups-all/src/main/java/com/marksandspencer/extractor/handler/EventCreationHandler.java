package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.LocationGroup;
import com.marksandspencer.extractor.domain.event.LocationGroupsEvent;
import com.marksandspencer.extractor.domain.kafka.RawLocationGroupsEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.concurrent.ExecutionException;

@Component
public class EventCreationHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    @Autowired
    private final KafkaMessageSender kafkaMessageSender;


    private static final String SOURCE_PATH = "/api/locations/v1";

    private static final String GET_LOCATION_GROUPS_PATH = "/api/locations/v1/locationgroup/";

    private static final String CONTENT_TYPE = "application/json";

    private static final String TYPE = "enterpriseservices.locationgroups.all";


    public EventCreationHandler(final KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;
    }

    public void process(final RawLocationGroupsEvent rawLocationGroupsEvent, LocationGroup locationGroup) {

        final LocationGroupsEvent locationGroupsEvent = buildEvent(rawLocationGroupsEvent, locationGroup);
        try {
            logger.info("Sending LocationGroups Event to Kafka : {}", locationGroupsEvent);
            kafkaMessageSender.sendMessage(locationGroupsEvent);
        } catch (InterruptedException e) {
            logger.error("Error occurred while sending Event.");
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            logger.error("Error occurred while sending Event.");
        }

    }

    public LocationGroupsEvent buildEvent(RawLocationGroupsEvent rawLocationGroupsEvent, LocationGroup locationGroup) {
        LocationGroupsEvent locationGroupsEvent = new LocationGroupsEvent();
        locationGroupsEvent.setData(locationGroup);
        locationGroupsEvent.setDatacontenttype(CONTENT_TYPE);
        if (rawLocationGroupsEvent.getId() != null) {
            locationGroupsEvent.setId(rawLocationGroupsEvent.getId().getData());
        }
        locationGroupsEvent.setIdoc(rawLocationGroupsEvent.getGlnLocationGroups().getIdocNumber());
        locationGroupsEvent.setSource(SOURCE_PATH);
        locationGroupsEvent.setSpecversion("1.0");
        locationGroupsEvent.setSubject(GET_LOCATION_GROUPS_PATH + locationGroup.getLocationId());

        if (null != rawLocationGroupsEvent.getClusterTime()) {
            long date = Long.parseLong(rawLocationGroupsEvent.getClusterTime().getTimestamp().getT());
            Date eventTime = new Date(date * 1000);
            locationGroupsEvent.setTime(eventTime.toInstant());
        }

        locationGroupsEvent.setType(TYPE);
        return locationGroupsEvent;
    }

}
