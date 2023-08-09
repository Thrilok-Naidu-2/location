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

	public LocationGroupsEvent sendMessage(final LocationGroupsEvent locationGroupsEvent) throws Exception {
		try {
			logger.info("Sending Event Message to Kafka: message='{}' to topic='{}'", locationGroupsEvent, topic);
			ProducerRecord<String, LocationGroupsEvent> producerRecord = new ProducerRecord<>(topic, locationGroupsEvent);
			Future<SendResult<String, LocationGroupsEvent>> record = kafkaTemplate.send(producerRecord);
			RecordMetadata metadata = record.get().getRecordMetadata();
			logger.info("Recording partition: {}, offset: {} , topic: {}", metadata.partition(), metadata.offset(), metadata.topic());
			logger.info("event generated successfully for locationGroup Id: " + locationGroupsEvent.getData().getLocationId() + ", IDoc no: " + locationGroupsEvent.getIdoc() + ", offset: " + metadata.offset() + " , topic:" + metadata.topic());
			kafkaTemplate.flush();
		} catch (Exception exception) {
			logger.error("Kafka event generation failed for locationGroup Id: " + locationGroupsEvent.getData().getLocationId() + ", IDoc no: " + locationGroupsEvent.getIdoc() + " with exception: " + exception.getMessage());
			throw exception;
		}
		return locationGroupsEvent;
	}
}
