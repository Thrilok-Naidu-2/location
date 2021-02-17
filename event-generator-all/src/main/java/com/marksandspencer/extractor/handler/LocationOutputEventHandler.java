package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.OutputEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LocationOutputEventHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${baseProductUrl}")
    private String baseUrl;

    private final KafkaMessageSender kafkaMessageSender;

    public LocationOutputEventHandler(final KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;
    }

    public void process(final OutputEvent outputEvent) {
        try {
            logger.info("Sending Location Event to Kafka :" + outputEvent.toString());
            kafkaMessageSender.sendMessage(outputEvent);
        } catch (Exception e) {
            logger.error("Error occurred while sending Location Event.");
        }
    }
}
