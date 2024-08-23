package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.event.LocationTimes;
import com.marksandspencer.extractor.domain.event.LocationTimesEvent;
import com.marksandspencer.extractor.domain.kafka.RawLocationTimesEvent;
import com.marksandspencer.extractor.factory.LocationTimesFactory;
import com.marksandspencer.extractor.factory.events.LocationTimesInputEventFactory;
import com.marksandspencer.extractor.handler.EventCreationHandler;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class EventCreationHandlerTest {

    private final KafkaMessageSender kafkaMessageSender = mock(KafkaMessageSender.class);


    private final EventCreationHandler eventCreationHandler = new EventCreationHandler(kafkaMessageSender);

    private static final String ID = "826099133B000000022B022C0100296E5A1004D3A1FAD931F04156B369C2B024707832463C5F6964003C35303132303638303037383636000004";

    private static final String DEFAULT_LOCATION_ID = "5012068007865";

    private static final String DEFAULT_IDOC_NO = "AGO8LhELHa2NI3F7x7TgrYOYxOxR";


    private static final RawLocationTimesEvent EVENTINPUT = LocationTimesInputEventFactory.buildInputEvent();

    private static final LocationTimes LOCATION_TIMES = LocationTimesFactory.getLocationTimes();

    @Test
    public void testEventSenderIfLocationTimesEventIsEmitted() throws Exception {

        eventCreationHandler.process(EVENTINPUT, LOCATION_TIMES);

        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    @Test
    public void testEventSenderIfEventAttributesAreValid() throws Exception {

        final LocationTimesEvent locationTimesEvent = eventCreationHandler.buildEvent(EVENTINPUT, LOCATION_TIMES);
        assertEquals(ID, locationTimesEvent.getId());
        assertNotNull(locationTimesEvent.getData());
        assertEquals(DEFAULT_LOCATION_ID, locationTimesEvent.getData().getLocationId());
        assertEquals(DEFAULT_IDOC_NO, locationTimesEvent.getIdoc());
    }
}
