package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.location.times.LocationTimes;
import com.marksandspencer.extractor.exception.MarshallingException;
import com.marksandspencer.extractor.handler.LocationTimesUpdateMessageHandler;
import com.marksandspencer.extractor.parser.location.times.LocationTimesParser;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

public class LocationTimesExtractor {

    private static final String MDC_KEY_TRANSACTION_ID = "transactionId";

    private static final String MDC_KEY_OFFSET = "offset";

    public static final String MDC_KEY_MESSAGE_ID = "messageId";

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Autowired
    private LocationTimesUpdateMessageHandler locationTimesUpdateHandler;

    @Autowired
    private LocationTimesParser locationTimesParser;

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record) {
        try {
            MDC.put(MDC_KEY_TRANSACTION_ID, UUID.randomUUID().toString());
            MDC.put(MDC_KEY_OFFSET, String.valueOf(record.offset()));

            logger.info("STARTED: Message processing for location times.");

            SiteCdf siteCdf = unmarshal(record);

            extractMessageId(siteCdf);

            List<LocationTimes> allLocationTimes = getAllLocationTimes(siteCdf);

            processLocationTimes(allLocationTimes);

            logger.info("FINISHED: Message processing for location times.");

        } finally {
            MDC.clear();
            latch.countDown();
        }
    }

    private SiteCdf unmarshal(ConsumerRecord<?, ?> record) {
        try {
            logger.info("Unmarshalling message.");

            SiteCdf siteCdf = (SiteCdf) FileUtils.convertXmlStringToObject((String) record.value(), SiteCdf.class);

            if (siteCdf == null) {
                throw new MarshallingException("Unmarshalling returned null.");
            }

            return siteCdf;

        } catch (Exception e) {
            logger.error("Error while unmarshalling message.", e);
            throw e;
        }
    }

    private void extractMessageId(SiteCdf siteCdf) {
        SiteCdf.Header header = siteCdf.getHeader();

        if (header != null) {
            String messageId = header.getMessageId();
            MDC.put(MDC_KEY_MESSAGE_ID, messageId);
        } else {
            logger.warn("Could not retrieve message ID because there is no header.");
        }
    }

    private List<LocationTimes> getAllLocationTimes(SiteCdf siteCdf) {
        try {
            logger.info("Parsing message.");
            return locationTimesParser.parse(siteCdf);
        } catch (Exception e) {
            logger.error("Error while parsing message.", e);
            throw e;
        }
    }

    private void processLocationTimes(List<LocationTimes> allLocationTimes) {
        try {
            int locationSize = allLocationTimes != null ? allLocationTimes.size() : 0;
            logger.info("Processing location times for " + locationSize + " locations.");

            locationTimesUpdateHandler.processLocationTimes(allLocationTimes);
        } catch (Exception e) {
            logger.error("Error while processing location times.", e);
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
