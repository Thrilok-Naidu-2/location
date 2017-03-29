package com.marksandspencer.location.kafka;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.service.LocationService;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;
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

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record) {
        final XStream xStream = new XStream(new StaxDriver());
        xStream.processAnnotations(Location.class);
        xStream.ignoreUnknownElements();

        final Location msg = (Location) xStream.fromXML((String) record.value());
        locationService.addLocation(msg);
        latch.countDown();
    }

}
