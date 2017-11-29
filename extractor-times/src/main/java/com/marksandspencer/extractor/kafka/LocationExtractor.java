package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.LocationUpdateMessageHandler;
import com.marksandspencer.extractor.parser.I005Parser;
import com.marksandspencer.extractor.repository.LocationRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.concurrent.CountDownLatch;

public class LocationExtractor {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private LocationUpdateMessageHandler locationUpdateHandler;

    @Autowired
    private I005Parser i005Parser;

    @Autowired
    private LocationTimesExtractor locationTimesExtractor;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record) {
        try {
            locationTimesExtractor.extract(record);

            latch.countDown();

        } finally {
            MDC.clear();
        }

    }
}
