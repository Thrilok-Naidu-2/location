package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.handler.LocationUpdateMessageHandler;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.List;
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
    public void listen(final ConsumerRecord<?, ?> record) {
        SiteCdf siteCdf = null;
        try {
            logger.info("Reading message from Kafka at offset " + record.offset());
            siteCdf = (SiteCdf) FileUtils.convertXmlStringToObject((String) record.value(), SiteCdf.class);
            logger.info("Message successfully read from Kafka at offset " + record.offset());
        } catch (Exception e) {
            logger.info("Message unsuccessfully read from Kafka at offset " + record.offset());
            logger.info(e.getMessage());
        }

        String messageId = "";

        if (siteCdf != null && siteCdf.getHeader() != null) {
            messageId = siteCdf.getHeader().getMessageId();
            logger.info("Parsing message with Kafka offset " + record.offset() + " The Message ID: " + messageId);
        } else {
            logger.info("Parsing message with Kafka offset " + record.offset() + " No Message ID found");
        }

        List<Location> locationList = null;

        try {
            locationList = i005Parser.parse(siteCdf);
            logger.info("Successfully parsed record with Message ID: " + ( messageId != null ? messageId : "" ));
        } catch (Exception e) {
            logger.info("Unsuccessfully parsed record with Message ID: " + ( messageId != null ? messageId : "" ));
            logger.info(e.getMessage());
        }

        final int locationSize = ( locationList != null ? locationList.size() : 0 );

        logger.info( locationSize + " locations found.");

        int index = 1;

        for (Location location : locationList) {
            logger.info("Storing location " + index + " of " + locationSize + " locations. The current location's locationID is: " + location.getLocationId());
            final Location existingLocation = locationRepository.findByLocationId(location.getLocationId());
            if (existingLocation != null) {
                logger.info("Location with location ID: " + location.getLocationId() + " already exists");
                locationUpdateHandler.processMessageIfMoreRecentThanExisting(location, existingLocation);
                logger.info("Location with location ID: " + location.getLocationId() + " updated successfully");
            } else {
                locationRepository.save(location);
                logger.info("Location with location ID: " + location.getLocationId() + "saved successfully");
            }

            index++;
        }
        latch.countDown();
    }
}
