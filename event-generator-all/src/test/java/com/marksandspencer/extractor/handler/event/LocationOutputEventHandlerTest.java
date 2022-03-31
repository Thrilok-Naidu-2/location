package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.event.OutputEvent;
import com.marksandspencer.extractor.handler.factory.OutputEventFactory;
import com.marksandspencer.extractor.handler.LocationOutputEventHandler;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

public class LocationOutputEventHandlerTest {

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);

    private final LocationOutputEventHandler locationOutputEventHandler = new LocationOutputEventHandler(kafkaMessageSender);

    private static final OutputEvent OUTPUT_EVENT = OutputEventFactory.buildOutputEvent();

    @Test
    public void testHandlerIfProductStatusEventIsEmitted() throws Exception {

        locationOutputEventHandler.process(OUTPUT_EVENT);

        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

}
