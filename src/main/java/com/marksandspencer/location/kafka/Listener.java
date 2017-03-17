package com.marksandspencer.location.kafka;

import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.repository.LocationRepository;
import com.marksandspencer.location.repository.MongoTestRepo;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

/**
 * Created by b8966378 on 16/03/2017.
 */
public class Listener {
    @Autowired
    private MongoTestRepo repository;

    @KafkaListener(id = "kafkaListener", topics = "topic1", group = "group")
    public void listen(ConsumerRecord<?, ?> record) {
        System.out.println("Test");
        System.out.println(record);
        KafkaMessage msg = new KafkaMessage((String) record.value());
        repository.save(msg);
    }
}
