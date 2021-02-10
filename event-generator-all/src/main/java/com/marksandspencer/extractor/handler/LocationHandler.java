package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.OutputEvent;
import com.marksandspencer.extractor.domain.kafka.InputEvent;
import com.marksandspencer.extractor.logging.LocationConstants;
import com.marksandspencer.extractor.parser.OutputEventParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LocationHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private LocationOutputEventHandler locationOutputEventHandler;

    @Autowired
    private OutputEventParser outputEventParser;

    public void processMessage(final InputEvent inputEvent) {
        final OutputEvent outputEvent = getDataFromEvent(inputEvent);
        sendOutPutEvent(outputEvent);
    }

    private OutputEvent getDataFromEvent(final InputEvent message) {
        OutputEvent outputEvent = null;

        try {
            outputEvent = outputEventParser.parseEvent(message);
            logger.info("Successfully parsed event for sending");
        } catch (Exception e) {
            logger.error("Unsuccessfully parsed event for sending", e);
        }

        return outputEvent;
    }

    protected void sendOutPutEvent(final OutputEvent outputEvent) {
        MDC.put("id", outputEvent.getId());
        try {
            locationOutputEventHandler.process(outputEvent);
        } finally {
            MDC.remove(LocationConstants.ID);
        }
    }
}

