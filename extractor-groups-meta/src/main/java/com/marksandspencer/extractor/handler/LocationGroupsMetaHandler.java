package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0006Message;
import com.marksandspencer.extractor.domain.persistence.LocationGroupsMetaData;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import com.marksandspencer.extractor.parser.MetaDataParser;
import com.marksandspencer.extractor.repository.LocationGroupsMetaDataRepository;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LocationGroupsMetaHandler {

    @Autowired
    private KafkaMessageParser kafkaMessageParser;

    @Autowired
    private MetaDataParser metaDataParser;

    @Autowired
    private LocationGroupsMetaDataRepository locationGroupsMetaDataRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void process(final ConsumerRecord<?, ?> consumerRecord) {
        try {
            I0006Message i0006Message = kafkaMessageParser.unmarshalI0006Message(consumerRecord);
            process(i0006Message);
        } catch (Exception e) {
            logger.error("Message processing failed.", e);
        } finally {
            MDC.clear();
        }
    }

    private void process(final I0006Message message) {
        logWithMessageId(message);
        logger.debug("Processing message.");
        List<LocationGroupsMetaData> metaDataList = metaDataParser.parse(message);
        saveLocationGroupsMetaData(metaDataList);
    }

    private void logWithMessageId(final I0006Message i0006Message) {
        if (i0006Message != null && i0006Message.getHeader() != null) {
            String messageId = i0006Message.getHeader().getMessageId();
            MDC.put("messageId", messageId);
        } else {
            logger.warn("No Message ID found for message");
        }
    }

    protected void saveLocationGroupsMetaData(final List<LocationGroupsMetaData> metaDataList) {
        try {
            locationGroupsMetaDataRepository.saveAll(metaDataList);
            logger.debug("metaData is saved");
        } catch (Exception e) {
            logger.error("metaData could not be saved", e);
        }
    }

    public LocationGroupsMetaDataRepository getLocationGroupsMetaDataRepository() {
        return locationGroupsMetaDataRepository;
    }

    public void setLocationGroupsMetaDataRepository(final LocationGroupsMetaDataRepository locationGroupsMetaDataRepository) {
        this.locationGroupsMetaDataRepository = locationGroupsMetaDataRepository;
    }
}
