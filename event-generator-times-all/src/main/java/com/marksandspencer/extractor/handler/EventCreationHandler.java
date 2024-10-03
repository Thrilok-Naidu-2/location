package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.LocationTimes;
import com.marksandspencer.extractor.domain.event.LocationTimesEvent;
import com.marksandspencer.extractor.domain.kafka.RawLocationTimesEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class EventCreationHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${baseProductUrl}")
    private String baseUrl;

    @Autowired
    private final KafkaMessageSender kafkaMessageSender;

    private static final String SOURCE_PATH = "/api/locations/v1";

    private static final String GET_LOCATION_TIMES_PATH = "/api/locations/v1/times/";

    private static final String CONTENT_TYPE = "application/json";

    private static final String TYPE = "enterpriseservices.locationtimes.all";


    public EventCreationHandler(final KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;
    }

    public void process(final RawLocationTimesEvent rawLocationTimesEvent, LocationTimes locationTimes) {

        final LocationTimesEvent locationTimesEvent = buildEvent(rawLocationTimesEvent, locationTimes);
        try {
            logger.info("Sending LocationTimes Event to Kafka : {}", locationTimesEvent);
            kafkaMessageSender.sendMessage(locationTimesEvent);
        } catch (Exception e) {
            logger.error("Error occurred while sending Event.");
        }

    }

    public LocationTimesEvent buildEvent(RawLocationTimesEvent rawLocationTimesEvent, LocationTimes locationTimes) {
        LocationTimesEvent locationTimesEvent = new LocationTimesEvent();
        locationTimesEvent.setData(locationTimes);
        locationTimesEvent.setDatacontenttype(CONTENT_TYPE);
        if (rawLocationTimesEvent.getId() != null) {
            locationTimesEvent.setId(rawLocationTimesEvent.getId().getData());
        }
        locationTimesEvent.setIdoc(rawLocationTimesEvent.getLocationTimes().getTradingHours().getMessageId());
        locationTimesEvent.setSource(SOURCE_PATH);
        locationTimesEvent.setSpecversion("1.0");
        locationTimesEvent.setSubject(GET_LOCATION_TIMES_PATH + locationTimes.getLocationId());

        if (null != rawLocationTimesEvent.getClusterTime()) {
            long date = Long.parseLong(rawLocationTimesEvent.getClusterTime().getTimestamp().getT());
            Date eventTime = new Date(date * 1000);
            locationTimesEvent.setTime(eventTime.toInstant());
        }

        locationTimesEvent.setType(TYPE);
        return locationTimesEvent;
    }

}
