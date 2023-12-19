package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.exception.ParserException;
import com.marksandspencer.extractor.handler.LocationUpdateMessageHandler;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.parser.SiteCdfMessageMarshaller;
import com.marksandspencer.extractor.repository.LocationRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

import java.rmi.UnmarshalException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

@Component
public class LocationExtractor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private SiteCdfMessageMarshaller siteCdfMessageMarshaller;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private LocationUpdateMessageHandler locationUpdateHandler;

    @Autowired
    private I005Parser i005Parser;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(id = "${kafka.group}", topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> consumerRecord, Acknowledgment acknowledgment) throws UnmarshalException {
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", String.valueOf(consumerRecord.offset()));

            logger.debug("STARTED: Message processing for locations.");

            SiteCdf siteCdf = unmarshal(consumerRecord);

            extractMessageId(siteCdf);

            List<Location> locationList = getAllLocations(siteCdf);

            processLocations(locationList);

            logger.debug("FINISHED: Message processing for locations.");

        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
            latch.countDown();
        }

    }

    private void processLocations(final List<Location> locationList) {
        try {
            final int locationSize = (locationList != null ? locationList.size() : 0);
            logger.debug("Total locations found {}.", locationSize);

            locationUpdateHandler.processLocations(locationList);
        } catch (Exception e) {
            logger.error("Error occurred whilst processing locations", e);
            throw new ParserException("Error occurred whilst processing locations");
        }
    }

    private List<Location> getAllLocations(final SiteCdf siteCdf) {
        try {
            logger.debug("Parsing record");
            return i005Parser.parse(siteCdf);
        } catch (Exception e) {
            logger.error("Unsuccessfully parsed record ", e);
            throw new ParserException("Unsuccessfully parsed record");
        }
    }

    private SiteCdf unmarshal(ConsumerRecord<?, ?> consumerRecord) throws UnmarshalException {
        try {
            logger.debug("Unmarshalling message.");
            return siteCdfMessageMarshaller.unmarshal(consumerRecord);
        } catch (Exception e) {
            logger.error("Error while unmarshalling message.", e);
            throw new UnmarshalException("Error while unmarshalling message.");
        }
    }

    private void extractMessageId(SiteCdf i005Message) {
        SiteCdf.Header header = i005Message.getHeader();

        if (header != null) {
            String messageId = header.getMessageId();
            MDC.put("sapMessageId", messageId);
        } else {
            logger.warn("Could not retrieve message ID because there is no header.");
        }
    }
}
