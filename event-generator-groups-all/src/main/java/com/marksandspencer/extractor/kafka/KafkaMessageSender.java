package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.LocationGroupsEvent;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.dest-event-topic}")
    private String topic;

    private final KafkaTemplate<String, LocationGroupsEvent> kafkaTemplate;

    @Autowired
    public KafkaMessageSender(KafkaTemplate<String, LocationGroupsEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public LocationGroupsEvent sendMessage(final LocationGroupsEvent locationGroupsEvent) throws ExecutionException, InterruptedException {
        try {
            logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", locationGroupsEvent, topic);
            ProducerRecord<String, LocationGroupsEvent> producerRecord = new ProducerRecord<>(topic, locationGroupsEvent);
            Future<SendResult<String, LocationGroupsEvent>> futureSendResult = kafkaTemplate.send(producerRecord);
            RecordMetadata metadata = futureSendResult.get().getRecordMetadata();
            String topicName = metadata.topic();
            logger.info("Recording partition: {}, offset: {} , topic: {}", metadata.partition(), metadata.offset(), topicName);
            logger.info("event generated successfully for locationGroup Id: {}, IDoc no: {}, offset: {}, topic: {}", locationGroupsEvent.getData().getLocationId(), locationGroupsEvent.getIdoc(), metadata.offset(), topicName);
            kafkaTemplate.flush();
        } catch (InterruptedException interruptedException) {
            logger.error("Kafka event generation failed for locationGroup Id: {}, IDoc no: {} with exception: {}", locationGroupsEvent.getData().getLocationId(), locationGroupsEvent.getIdoc(), interruptedException.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            logger.error("Kafka event generation failed for locationGroup Id: {}, IDoc no: {} with exception: {}", locationGroupsEvent.getData().getLocationId(), locationGroupsEvent.getIdoc(), exception.getMessage());
        }
        return locationGroupsEvent;
    }
}
