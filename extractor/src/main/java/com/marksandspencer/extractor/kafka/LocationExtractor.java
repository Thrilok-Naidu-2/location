package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.handler.LocationUpdateMessageHandler;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

public class LocationExtractor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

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

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
        try {
            SiteCdf siteCdf = null;
            try {
                MDC.put("transactionId", UUID.randomUUID().toString());
                MDC.put("offset", String.valueOf(record.offset()));
                logger.info("Reading message from Kafka ");
                siteCdf = (SiteCdf) FileUtils.convertXmlStringToObject((String) record.value(), SiteCdf.class);
                logger.info("Message successfully read from Kafka ");
            } catch (Exception e) {
                logger.error("Message unsuccessfully read from Kafka ", e);
                throw e;
            }

            String messageId = "";
            if (siteCdf != null && siteCdf.getHeader() != null) {
                messageId = siteCdf.getHeader().getMessageId();
                MDC.put("messageId", messageId);
                logger.info("Parsing message ");
            } else {
                logger.warn("Parsing message. No messageId found");
            }

            List<Location> locationList = null;
            try {
                locationList = i005Parser.parse(siteCdf);
                logger.info("Successfully parsed record ");
            } catch (Exception e) {
                logger.error("Unsuccessfully parsed record ", e);
                throw e;
            }

            try {
                final int locationSize = (locationList != null ? locationList.size() : 0);
                logger.info(locationSize + " locations found ");
                for (Location location : locationList) {
                    MDC.put("locationId", location.getLocationId());
                    final Location existingLocation = locationRepository.findByLocationId(location.getLocationId());
                    if (existingLocation != null) {
                        logger.info("Location already exists");
                        locationUpdateHandler.processMessageIfMoreRecentOrSameAsExisting(location, existingLocation);
                        logger.info("Location updated successfully");
                    } else {
                        locationRepository.save(location);
                        logger.info("Location saved successfully");
                    }

                }
            } catch (Exception e) {
                logger.error("Error occurred whilst trying to save/update record.", e);
                throw e;
            }
            acknowledgment.acknowledge();
            latch.countDown();

        } finally {
            MDC.clear();
        }

    }
}
