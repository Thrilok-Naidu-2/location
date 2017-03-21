package com.marksandspencer.location.kafka;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.repository.MongoTestRepo;
import com.thoughtworks.xstream.XStream;
import com.thoughtworks.xstream.io.xml.StaxDriver;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.concurrent.CountDownLatch;

/**
 * Created by b8966378 on 16/03/2017.
 */
public class Listener {
    @Autowired
    private LocationRepository repository;

    public CountDownLatch getLatch() {
        return latch;
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "topic1")
    public void listen(ConsumerRecord<?, ?> record) {
        XStream xStream = new XStream(new StaxDriver());
        xStream.processAnnotations(Location.class);
        xStream.ignoreUnknownElements();

        //KafkaMessage msg = new KafkaMessage((String) record.value());
        //repository.save(msg);
        //latch.countDown();

        Location msg = (Location) xStream.fromXML((String) record.value());
        repository.save(msg);
        latch.countDown();
    }
}
