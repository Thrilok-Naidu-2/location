package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import static com.marksandspencer.helper.FileUtils.readFile;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class I005MessageMarshallerTest {

	private static final String MESSAGE_TO_UNMARSHAL = "com/marksandspencer/extractor/parser/i005-test-message-for-marshaller.xml";

	private static final String EMPTY_MESSAGE = "com/marksandspencer/extractor/parser/empty-message.xml";

	private static final String NON_XML_MESSAGE = "com/marksandspencer/extractor/parser/non-xml-message.json";

	@Mock
	private ConsumerRecord<?, String> record;

	private I005MessageMarshaller i005MessageMarshaller = new I005MessageMarshaller();

	@Test
	public void successsfulUnmarshalling() {

		String i005MessageContent = readFile(MESSAGE_TO_UNMARSHAL);

		when(record.value()).thenReturn(i005MessageContent);

		I005Message unmarshalledMessage = i005MessageMarshaller.unmarshal(record);

		assertNotNull(unmarshalledMessage);
	}

	@Test(expected = Exception.class)
	public void unmarshallingShouldFailForEmptyMessage() {

		String i005MessageContent = readFile(EMPTY_MESSAGE);

		when(record.value()).thenReturn(i005MessageContent);

		i005MessageMarshaller.unmarshal(record);
	}

	@Test(expected = Exception.class)
	public void unmarshallingShouldFailForNonXmlMessage() {

		String i005MessageContent = readFile(NON_XML_MESSAGE);

		when(record.value()).thenReturn(i005MessageContent);

		i005MessageMarshaller.unmarshal(record);
	}

}