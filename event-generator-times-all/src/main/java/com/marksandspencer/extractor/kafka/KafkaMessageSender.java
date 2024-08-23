package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.LocationTimesEvent;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.dest-event-topic}")
    private String topic;

    private final KafkaTemplate<String, LocationTimesEvent> kafkaTemplate;

    @Autowired
    public KafkaMessageSender(KafkaTemplate<String, LocationTimesEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public LocationTimesEvent sendMessage(final LocationTimesEvent locationTimesEvent) {
        try {
            logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", locationTimesEvent, topic);
            ProducerRecord<String, LocationTimesEvent> producerRecord = new ProducerRecord<>(topic, locationTimesEvent);
            Future<SendResult<String, LocationTimesEvent>> futureSendResult = kafkaTemplate.send(producerRecord);
            RecordMetadata metadata = futureSendResult.get().getRecordMetadata();
            String topicName = metadata.topic();
            logger.info("Recording partition: {}, offset: {}, topic: {}", metadata.partition(), metadata.offset(), topicName);
            logger.info("Event generated successfully for locationTimes Id: {}, IDoc no: {}, offset: {}, topic: {} ", locationTimesEvent.getData().getLocationId(), locationTimesEvent.getIdoc(), metadata.offset(), topicName);
            kafkaTemplate.flush();
        } catch (InterruptedException interruptedException) {
            logger.error("Kafka event generation failed for locationTimes Id: {}, IDoc no: {} with exception: {}", locationTimesEvent.getData().getLocationId(), locationTimesEvent.getIdoc(), interruptedException.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            logger.error("Kafka event generation failed for locationTimes Id: {}, IDoc no: {} with exception: {}", locationTimesEvent.getData().getLocationId(), locationTimesEvent.getIdoc(), exception.getMessage());
        }
        return locationTimesEvent;
    }
}
