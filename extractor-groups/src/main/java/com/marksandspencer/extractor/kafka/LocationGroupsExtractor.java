package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.wrappers.UpdateParseResultsWrapper;
import com.marksandspencer.extractor.handler.LocationGroupCreateUpdateHandler;
import com.marksandspencer.extractor.handler.LocationGroupDeletionHandler;
import com.marksandspencer.extractor.handler.LocationGroupMessageHandler;
import com.marksandspencer.extractor.parser.I0006MessageUpdateParser;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

/**
 * Created by 1267671 on 4/25/2018.
 */

@Service
public class LocationGroupsExtractor {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private static final String MDC_KEY_MESSAGE_TYPE = "messageType";

    private static final String MDC_KEY_TRANSACTION_ID = "transactionId";

    public static final String MDC_KEY_OFFSET = "offset";

    private static final String MDC_KEY_MESSAGE_ID = "sapMessageId";

    private static final String I0006_MESSAGE_TYPE = "I0006";

    private CountDownLatch latch = new CountDownLatch(1);

    @Autowired
    private LocationGroupDeletionHandler locationGroupDeletionHandler;

    @Autowired
    private I0006MessageUpdateParser i0006MessageUpdateParser;

    @Autowired
    private LocationGroupCreateUpdateHandler locationGroupCreateUpdateHandler;

    @Autowired
    private LocationGroupMessageHandler locationGroupMessageHandler;


    @KafkaListener(id = "${kafka.group}", topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            I0006Message i0006Message = null;
            try {
                MDC.put(MDC_KEY_MESSAGE_TYPE, I0006_MESSAGE_TYPE);
                MDC.put(MDC_KEY_TRANSACTION_ID, UUID.randomUUID().toString());
                MDC.put(MDC_KEY_OFFSET, String.valueOf(record.offset()));

                logger.debug("STARTED: Reading message from Kafka for Location Group.");

                i0006Message = (I0006Message) FileUtils.convertXmlStringToObject((String) record.value(), I0006Message.class);
                extractMessageId(i0006Message);
                Map<String, String> metaDataMap = new HashMap(1);
                metaDataMap.put("offset", String.valueOf(record.offset()));
                this.locationGroupMessageHandler.processMessage(i0006Message, metaDataMap);

                logger.debug("Message successfully read from Kafka ");
            } catch (Exception e) {
                logger.warn("Reading message from Kafka failed ", e);
                throw e;
            }

            /*locationGroupDeletionHandler.processMessage(i0006Message);
            UpdateParseResultsWrapper parseResultsWrapper = getAllLocationsGroups(i0006Message);
            locationGroupCreateUpdateHandler.processLocationGroupList(parseResultsWrapper);*/
        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
            latch.countDown();
        }

    }

    private void extractMessageId(I0006Message i0006Message) {
        I0006Message.Header header = i0006Message.getHeader();

        if (header != null) {
            String messageId = header.getMessageId();
            MDC.put(MDC_KEY_MESSAGE_ID, messageId);
        } else {
            logger.warn("Could not retrieve message ID because there is no header.");
        }
    }

    private UpdateParseResultsWrapper getAllLocationsGroups(I0006Message i0006Message) {
        try {
            return i0006MessageUpdateParser.parse(i0006Message);
        } catch (Exception e) {
            logger.error("Error while parsing message.", e);
            throw e;
        }
    }

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }
}
