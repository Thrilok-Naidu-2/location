package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.InputEvent;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private LocationHandler locationHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> record) {
        try {
            InputEvent inputEvent = kafkaMessageParser.unmarshal(record);
            process(inputEvent);
        } catch (Exception e) {
            logger.error("Processing event failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final InputEvent inputEvent) {
        logWithLocationId(inputEvent);
        logWithId(inputEvent);
        logger.info("Processing event.");
        locationHandler.processMessage(inputEvent);
    }

    private void logWithLocationId(final InputEvent inputEvent) {
        if (inputEvent != null && inputEvent.getFullDocument() != null && inputEvent.getFullDocument() != null) {
            String locationId = inputEvent.getFullDocument().getLocationId();
            MDC.put("locationId", locationId);
        } else {
            logger.warn("No locationId found for message");
        }
    }

    private void logWithId(final InputEvent inputEvent) {
        if (inputEvent != null && inputEvent.getId() != null) {
            String id = inputEvent.getId().getData();
            MDC.put("id", id);
        } else {
            logger.warn("No id found for message");
        }
    }
}
