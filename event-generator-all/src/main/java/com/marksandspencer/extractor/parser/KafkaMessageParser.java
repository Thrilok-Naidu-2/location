package com.marksandspencer.extractor.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.extractor.domain.kafka.InputEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class KafkaMessageParser {

    @Autowired
    private ObjectMapper jacksonObjectMapper;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public InputEvent unmarshal(final ConsumerRecord<?, ?> record) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(record.offset()));
            MDC.put("partition", Objects.toString(record.partition()));
            //logger.info("Reading message from Kafka");
            InputEvent inputEvent = unmarshal((String) record.value());
            //logger.info("Message successfully read from Kafka");
            return inputEvent;
        } catch (Exception e) {
            logger.error("Event unsuccessfully read from Kafka due to invalid json.", e);
            throw e;
        }
    }

    public InputEvent unmarshal(final String json) {
        InputEvent inputEvent = null;
        try {
            inputEvent = jacksonObjectMapper.readValue(json, InputEvent.class);
        } catch (Exception e) {
            logger.error("event parsing failed", e);
        }
        return inputEvent;
    }

}
