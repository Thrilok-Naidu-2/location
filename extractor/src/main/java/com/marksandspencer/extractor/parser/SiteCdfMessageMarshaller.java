package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.SiteCdf;
import com.marksandspencer.extractor.exception.MarshallingException;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;

@Component
public class SiteCdfMessageMarshaller {

    public SiteCdf unmarshal(ConsumerRecord<?, ?> consumerRecord) {

        SiteCdf i005Message = (SiteCdf) FileUtils.convertXmlStringToObject((String) consumerRecord.value(), SiteCdf.class);

        if (i005Message == null) {
            throw new MarshallingException("Unmarshalling returned null.");
        }

        return i005Message;
    }
}
