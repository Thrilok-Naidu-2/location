package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.helper.FileUtils;
import com.thoughtworks.xstream.XStream;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class KafkaMessageParser {

    @Autowired
    @Qualifier("i0006XStream")
    private XStream xStream;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public I0006Message unmarshalI0006Message(final ConsumerRecord<?, ?> record) {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", Objects.toString(record.offset()));
            logger.info("Reading message from Kafka");
            I0006Message i0006Message = (I0006Message) FileUtils.convertXmlStringToObject((String) record.value(), I0006Message.class);
            logger.info("Message successfully read from Kafka");
            System.out.println("unmarshalled message");
            return i0006Message;
        } catch (Exception e) {
            logger.error("Message unsuccessfully read from Kafka due to invalid XML.", e);
            throw e;
        }
    }
}
