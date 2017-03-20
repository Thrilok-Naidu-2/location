package com.marksandspencer.location.repository;

import com.marksandspencer.location.kafka.KafkaMessage;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MongoTestRepo extends MongoRepository<KafkaMessage, String> {
    List<KafkaMessage> findByMessage(String message);
}
