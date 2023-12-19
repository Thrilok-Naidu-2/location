package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.RawLocationTimesEvent;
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
    private LocationTimesHandler locationTimesHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            RawLocationTimesEvent rawLocationTimesEvent = kafkaMessageParser.unmarshal(consumerRecord);
            process(rawLocationTimesEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final RawLocationTimesEvent rawLocationTimesEvent) {
        if (rawLocationTimesEvent != null && rawLocationTimesEvent.getId() != null) {
            logger.info("Processing message.");
            locationTimesHandler.processLocationTimes(rawLocationTimesEvent);
        }
    }


}
