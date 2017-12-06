package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.stereotype.Component;

@Component
public class I005MessageMarshaller {

	public I005Message unmarshal(ConsumerRecord<?, ?> record) {
		return (I005Message) FileUtils.convertXmlStringToObject((String) record.value(), I005Message.class);
	}
}
