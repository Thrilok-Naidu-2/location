package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.event.LocationTimesEvent;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.Future;

@Component
public class KafkaMessageSender {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${kafka.dest-event-topic}")
	private String topic;

	private final KafkaProducer kafkaProducer;

	@Autowired
	public KafkaMessageSender(final KafkaProducer kafkaProducer) {
		this.kafkaProducer = kafkaProducer;
	}

	public LocationTimesEvent sendMessage(final LocationTimesEvent locationTimesEvent) throws Exception {
		try {
			logger.debug("Sending Event Message to Kafka: message='{}' to topic='{}'", locationTimesEvent, topic);
			Future<RecordMetadata> record = kafkaProducer.send(new ProducerRecord(topic, locationTimesEvent));
			RecordMetadata messageMetaData = record.get();
			logger.info("Recording partition:" + messageMetaData.partition() + ", offset: " + messageMetaData.offset() + " , topic:" + messageMetaData.topic());
			logger.info("event generated successfully for locationTimes Id: " + locationTimesEvent.getData().getLocationId() + ", IDoc no: " + locationTimesEvent.getIdoc() + ", offset: " + messageMetaData.offset() + " , topic:" + messageMetaData.topic());
			kafkaProducer.flush();
		} catch (Exception exception) {
			logger.error("Kafka event generation failed for locationTimes Id: " + locationTimesEvent.getData().getLocationId() + ", IDoc no: " + locationTimesEvent.getIdoc() + " with exception: " + exception.getMessage());
			throw exception;
		}
		return locationTimesEvent;
	}
}
