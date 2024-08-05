package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.handler.LocationGroupCreateUpdateHandler;
import com.marksandspencer.extractor.handler.LocationGroupDeletionHandler;
import com.marksandspencer.extractor.handler.LocationGroupMessageHandler;
import com.marksandspencer.extractor.parser.I0006MessageUpdateParser;
import com.marksandspencer.helper.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.KafkaException;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class LocationGroupsExtractorTest {

    @Mock
    private LocationGroupDeletionHandler locationGroupDeletionHandler;

    @Mock
    private I0006MessageUpdateParser i0006MessageUpdateParser;

    @Mock
    private LocationGroupCreateUpdateHandler locationGroupCreateUpdateHandler;

    @Mock
    private LocationGroupMessageHandler locationGroupMessageHandler;

    @InjectMocks
    private LocationGroupsExtractor locationGroupsExtractor;

    private boolean isExecutedSuccessfully = false;

    @Test
    public void shouldExecuteListen() throws IOException {
        String message = FileUtils.readFile("messages/i0006-e1klahm-for-content-with-required-fields.xml");
        ConsumerRecord<String, String> consumerRecord = new ConsumerRecord<String, String>("I0006", 1, 12345, null, message);
        locationGroupsExtractor.listen(consumerRecord, this::acknowledgeMessage);
        assertEquals(true, isExecutedSuccessfully);
    }

    @Test
    public void shouldThrowNullpointerExceptionUponListen() {
        String message = null;
        ConsumerRecord<String, String> consumerRecord = new ConsumerRecord<String, String>("I0006", 1, 12345, null, message);
        assertThrows(KafkaException.class,
                () -> locationGroupsExtractor.listen(consumerRecord, this::acknowledgeMessage));
    }

    private void acknowledgeMessage() {
        isExecutedSuccessfully = true;
    }


}
