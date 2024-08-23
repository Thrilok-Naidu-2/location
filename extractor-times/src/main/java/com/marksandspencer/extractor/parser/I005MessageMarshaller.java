package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.marksandspencer.extractor.exception.MarshallingException;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;

@Component
public class I005MessageMarshaller {

    public I005Message unmarshal(ConsumerRecord<?, ?> consumerRecord) {
        I005Message i005Message = (I005Message) FileUtils.convertXmlStringToObject((String) consumerRecord.value(), I005Message.class);

        if (i005Message == null) {
            throw new MarshallingException("Unmarshalling returned null.");
        }

        return i005Message;
    }
}
