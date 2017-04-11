package com.marksandspencer.location.kafka;

import com.marksandspencer.helper.FileUtils;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.service.LocationService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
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
        final Location location = (Location) FileUtils.convertXmlToObject((String) record.value(), Location.class);
        locationService.addLocation(location);
        latch.countDown();
    }

    @KafkaListener(topics = "${kafka.difftopic}")
    public void listenForDiffs(final ConsumerRecord<?, ?> record) {
        final String locationFileName = "sample-location.xml";
        final Location location = (Location) FileUtils.convertXmlFileToObject(locationFileName, Location.class);
        //final Location location = (Location) FileUtils.convertXMLToObject((String) record.value(), Location.class);

        final Location existingLocation = locationService.getLocationById(location.getLocationId());
        if (existingLocation != null) {
            storeDiff(location, existingLocation);
            locationService.updateLocation(location);
        } else {
            locationService.addLocation(location);
        }
        latch.countDown();
    }

    public void storeDiff(final Location location, final Location existingLocation) {
        final Javers javers = JaversBuilder.javers().build();
        final Diff diff = javers.compare(existingLocation, location);
        System.out.println(diff);
    }

}
