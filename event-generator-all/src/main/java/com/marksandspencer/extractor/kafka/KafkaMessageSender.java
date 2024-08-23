package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.OutputEvent;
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

    private final KafkaTemplate<String, OutputEvent> kafkaTemplate;

    @Autowired
    public KafkaMessageSender(KafkaTemplate<String, OutputEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendMessage(final OutputEvent event) {
        try {
            ProducerRecord<String, OutputEvent> producerRecord = new ProducerRecord<>(topic, event);
            Future<SendResult<String, OutputEvent>> futureSendResult = kafkaTemplate.send(producerRecord);
            RecordMetadata metadata = futureSendResult.get().getRecordMetadata();
            String topicName = metadata.topic();
            logger.info("Recording partition: {}, offset: {} , topic: {}", metadata.partition(), metadata.offset(), topicName);
            logger.info("event generated successfully for location Id: {}, IDoc no: {}, offset: {}, topic: {}", event.getData().getLocationId(), event.getIdoc(), metadata.offset(), topicName);
            kafkaTemplate.flush();
        } catch (InterruptedException exception) {
            logger.error("Kafka processing failed: {}", exception.getMessage());
            Thread.currentThread().interrupt();
        } catch (Exception exception) {
            logger.error("Kafka processing failed: {}", exception.getMessage());
        }
    }
}
