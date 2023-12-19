package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.GlnLocationGroups;
import com.marksandspencer.extractor.domain.kafka.RawLocationGroupsEvent;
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
    private LocationGroupsHandler locationGroupsHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            RawLocationGroupsEvent rawLocationGroupsEvent = kafkaMessageParser.unmarshal(consumerRecord);
            process(rawLocationGroupsEvent);
        } catch (Exception e) {
            logger.error("Processing message failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final RawLocationGroupsEvent rawLocationGroupsEvent) {
        if (rawLocationGroupsEvent != null && rawLocationGroupsEvent.getId() != null) {
            logWithMessageId(rawLocationGroupsEvent.getGlnLocationGroups());
            logWithIDocNum(rawLocationGroupsEvent.getGlnLocationGroups());
            logger.info("Processing message.");
            locationGroupsHandler.processLocationGroups(rawLocationGroupsEvent);
        }
    }

    private void logWithMessageId(final GlnLocationGroups glnLocationGroups) {
        if (glnLocationGroups.getMessageId() != null) {
            String messageId = glnLocationGroups.getMessageId();
            MDC.put("messageId", messageId);
        } else {
            logger.warn("No Message ID found for message");
        }
    }

    private void logWithIDocNum(final GlnLocationGroups glnLocationGroups) {
        if (glnLocationGroups.getIdocNumber() != null) {
            String iDocNum = glnLocationGroups.getIdocNumber();
            MDC.put("sourceTransactionId", iDocNum);
        } else {
            logger.warn("No IDocNum found for message");
        }
    }

}
