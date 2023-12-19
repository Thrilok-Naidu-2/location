package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.marksandspencer.extractor.domain.persistence.LocationTimes;
import com.marksandspencer.extractor.exception.MarshallingException;
import com.marksandspencer.extractor.exception.MessageValidationException;
import com.marksandspencer.extractor.handler.LocationTimesUpdateHandler;
import com.marksandspencer.extractor.parser.I005MessageMarshaller;
import com.marksandspencer.extractor.parser.I005MessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

/**
 * Note: It handles only the currently available location times source: I005 messages. It needs to be refactored according to the requirements when additional sources will be added.
 */
@Service
public class LocationTimesExtractor {

    private static final String MDC_KEY_MESSAGE_TYPE = "messageType";

    private static final String MDC_KEY_TRANSACTION_ID = "transactionId";

    private static final String MDC_KEY_OFFSET = "offset";

    private static final String MDC_KEY_MESSAGE_ID = "messageId";

    private static final String I005_MESSAGE_TYPE = "I005";

    private static final String UNMARSHALLING_MESSAGE = "Error while unmarshalling message.";

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private final I005MessageMarshaller i005MessageMarshaller;

    private final I005MessageParser i005MessageParser;

    private final LocationTimesUpdateHandler locationTimesUpdateHandler;

    private CountDownLatch latch = new CountDownLatch(1);

    public LocationTimesExtractor(final I005MessageMarshaller i005MessageMarshaller, final I005MessageParser i005MessageParser, final LocationTimesUpdateHandler locationTimesUpdateHandler) {
        this.i005MessageMarshaller = i005MessageMarshaller;
        this.i005MessageParser = i005MessageParser;
        this.locationTimesUpdateHandler = locationTimesUpdateHandler;
    }

    @KafkaListener(id = "${kafka.group}", topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> consumerRecord, Acknowledgment acknowledgment) {
        try {
            MDC.put(MDC_KEY_MESSAGE_TYPE, I005_MESSAGE_TYPE);
            MDC.put(MDC_KEY_TRANSACTION_ID, UUID.randomUUID().toString());
            MDC.put(MDC_KEY_OFFSET, String.valueOf(consumerRecord.offset()));

            logger.debug("STARTED: Message processing for location times.");

            I005Message i005Message = unmarshal(consumerRecord);

            extractMessageId(i005Message);

            List<LocationTimes> allLocationTimes = getAllLocationTimes(i005Message);

            processLocationTimes(allLocationTimes);

            logger.debug("FINISHED: Message processing for location times.");

        } finally {
            MDC.clear();
            acknowledgment.acknowledge();
            latch.countDown();
        }
    }

    private I005Message unmarshal(ConsumerRecord<?, ?> consumerRecord) {
        try {
            logger.debug("Unmarshalling message.");
            return i005MessageMarshaller.unmarshal(consumerRecord);
        } catch (Exception e) {
            logger.error(UNMARSHALLING_MESSAGE, e);
            throw new MarshallingException(UNMARSHALLING_MESSAGE);
        }
    }

    private void extractMessageId(I005Message i005Message) {
        I005Message.Header header = i005Message.getHeader();

        if (header != null) {
            String messageId = header.getMessageId();
            MDC.put(MDC_KEY_MESSAGE_ID, messageId);
        } else {
            logger.warn("Could not retrieve message ID because there is no header.");
        }
    }

    private List<LocationTimes> getAllLocationTimes(I005Message i005Message) {
        try {
            logger.debug("Parsing message.");
            return i005MessageParser.parse(i005Message);
        } catch (Exception e) {
            logger.error("Error while parsing message.", e);
            throw new MessageValidationException("Error while parsing message.");
        }
    }

    private void processLocationTimes(List<LocationTimes> allLocationTimes) {
        try {
            int locationSize = allLocationTimes != null ? allLocationTimes.size() : 0;
            logger.debug("Processing location times for {} locations.", locationSize);

            locationTimesUpdateHandler.processLocationTimes(allLocationTimes);
        } catch (Exception e) {
            logger.error("Error while processing location times.", e);
            throw new MessageValidationException("Error while processing location times.");
        }
    }

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

}
