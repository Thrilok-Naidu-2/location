package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.domain.kafka.I005Message;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static com.marksandspencer.helper.FileUtils.readFile;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class I005MessageMarshallerTest {

    private static final String MESSAGE_TO_UNMARSHAL = "com/marksandspencer/extractor/parser/i005-test-message-for-marshaller.xml";

    private static final String EMPTY_MESSAGE = "com/marksandspencer/extractor/parser/empty-message.xml";

    private static final String NON_XML_MESSAGE = "com/marksandspencer/extractor/parser/non-xml-message.json";

    @Mock
    private ConsumerRecord<?, String> record;

    private I005MessageMarshaller i005MessageMarshaller = new I005MessageMarshaller();

    @Test
    public void successsfulUnmarshalling() throws IOException {

        String i005MessageContent = readFile(MESSAGE_TO_UNMARSHAL);

        when(record.value()).thenReturn(i005MessageContent);

        I005Message unmarshalledMessage = i005MessageMarshaller.unmarshal(record);

        assertNotNull(unmarshalledMessage);
    }

    @Test
    public void unmarshallingShouldFailForEmptyMessage() throws IOException {

        String i005MessageContent = readFile(EMPTY_MESSAGE);

        when(record.value()).thenReturn(i005MessageContent);

        assertThrows(Exception.class,
                () -> i005MessageMarshaller.unmarshal(record));
    }

    @Test
    public void unmarshallingShouldFailForNonXmlMessage() throws IOException {

        String i005MessageContent = readFile(NON_XML_MESSAGE);

        when(record.value()).thenReturn(i005MessageContent);

        assertThrows(Exception.class,
                () -> i005MessageMarshaller.unmarshal(record));
    }

}