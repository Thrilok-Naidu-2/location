package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.handler.LocationUpdateMessageHandler;
import com.marksandspencer.extractor.logging.ExtractorLoggerConverter;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.List;
import java.util.concurrent.CountDownLatch;

@EnableAspectJAutoProxy(proxyTargetClass = true)
public class LocationExtractor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private LocationUpdateMessageHandler locationUpdateHandler;

    @Autowired
    private I005Parser i005Parser;

    @Autowired
    private ExtractorLoggerConverter userConverter;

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
        userConverter.setStuff(String.valueOf(record.offset()));
        testTester("id");
        try {
            //pojo.setREadingFromKafkaMessage(record.offset());
            MDC.put("offset", String.valueOf(record.offset()));
            logger.info("Reading message from Kafka at offset");

            siteCdf = (SiteCdf) FileUtils.convertXmlStringToObject((String) record.value(), SiteCdf.class);
            //pojo.setKafkaMessageReadSuccessfully(record.offset());
            logger.info("Message successfully read from Kafka at offset ");
        } catch (Exception e) {
            logger.info("Message unsuccessfully read from Kafka at offset ");
            logger.info(e.getMessage());
        }

        String messageId = "";

        if (siteCdf != null && siteCdf.getHeader() != null) {
            messageId = siteCdf.getHeader().getMessageId();
            userConverter.setStuff(messageId);
            MDC.put("Message ID", messageId);
            //pojo.parsingMessage(messageId);
            logger.info("Parsing message at given Kafka offset with given The Message ID");
        } else {
            logger.info("Parsing message at given Kafka offset with no Message ID found");
        }

        List<Location> locationList = null;

        try {
            locationList = i005Parser.parse(siteCdf);
            logger.info("Successfully parsed record with given Message ID");
        } catch (Exception e) {
            logger.info("Unsuccessfully parsed record with given Message ID");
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
                locationUpdateHandler.processMessage(location, existingLocation);
                logger.info("Location with location ID: " + location.getLocationId() + " updated successfully");
            } else {
                locationRepository.save(location);
                logger.info("Location with location ID: " + location.getLocationId() + "saved successfully");
            }

            index++;
        }
        latch.countDown();
    }

    public void testTester( final String id ) {
        id += id;
        id.toUpperCase();
        id.toLowerCase();
        logger.info("Location with location ID: blaaaaaah saved successfully" + id);
    }
}
