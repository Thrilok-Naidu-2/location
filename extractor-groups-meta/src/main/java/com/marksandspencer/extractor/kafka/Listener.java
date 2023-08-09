package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.exception.ExceptionConstants;
import com.marksandspencer.extractor.exception.KafkaException;
import com.marksandspencer.extractor.handler.LocationGroupsMetaHandler;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;

@Service
public class Listener {

	@Autowired
	private LocationGroupsMetaHandler locationGroupsMetaHandler;

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public CountDownLatch getLatch() {
		return latch;
	}

	public void resetLatch() {
		latch = new CountDownLatch(1);
	}

	private CountDownLatch latch = new CountDownLatch(1);

	@KafkaListener(id = "${kafka.group}", topics = "${kafka.topic}")
	public void consumeMessage(final ConsumerRecord<?, ?> record, Acknowledgment acknowledgment) {
		try {
			MDC.put("transactionId", UUID.randomUUID().toString());
			MDC.put("offSet", String.valueOf(record.offset()));
			locationGroupsMetaHandler.process(record);
			acknowledgment.acknowledge();
			latch.countDown();
		} catch (KafkaException exception) {
			if (exception.getErrorCode().equals(ExceptionConstants.KAFKA_READ_ERROR)) {
				acknowledgment.acknowledge();
				latch.countDown();
			}
		}
	}

}
