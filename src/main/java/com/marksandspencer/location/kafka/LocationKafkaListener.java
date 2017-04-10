package com.marksandspencer.location.kafka;

import com.marksandspencer.helper.FileUtils;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.service.LocationService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.concurrent.CountDownLatch;

/**
 * Created by b8966378 on 16/03/2017.
 */
public class LocationKafkaListener {
    @Autowired
    private LocationService locationService;

    @Autowired
    private LocationUpdateMessageHandler locationUpdateHandler;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record) {
        final Location location = (Location) FileUtils.convertXMLToObject((String) record.value(), Location.class);
        final Location existingLocation = locationService.getLocationById(location.getLocationId());
        if (existingLocation != null) {
            locationUpdateHandler.processMessage(location , existingLocation);
        } else {
            locationService.addLocation(location);
        }

        latch.countDown();
    }





}
