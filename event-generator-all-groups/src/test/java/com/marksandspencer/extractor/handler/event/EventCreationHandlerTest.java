package com.marksandspencer.extractor.handler.event;

import com.marksandspencer.extractor.domain.event.LocationGroup;
import com.marksandspencer.extractor.domain.event.LocationGroupsEvent;
import com.marksandspencer.extractor.domain.kafka.RawLocationGroupsEvent;
import com.marksandspencer.extractor.factory.LocationGroupsFactory;
import com.marksandspencer.extractor.factory.events.LocationGroupsInputEventFactory;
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

    private String pathToLocationGroups = "location-service.dev.platform.mnscorp.net/api/locations/v1/locationgroup/";

    private static final String BASE_URL = "baseUrl";

    private static final String ID = "8260080C7E0000003A2B022C0100296E5A10046B764F4FF50D483E9366C1640CB5F9D2463C5F6964003C303030303030303030303231313234353338000004";

    private static final String DEFAULT_LOCATION_ID = "5012068007865";

    private static final String DEFAULT_IDOC_NO = "0000001973169098";


    private static final String URL = "location-service.dev.platform.mnscorp.net";


    private static final RawLocationGroupsEvent EVENTINPUT = LocationGroupsInputEventFactory.buildInputEvent();

    private static final LocationGroup LOCATION_GROUP = LocationGroupsFactory.getLocationGroup();

    @Test
    public void testEventSenderIfLocationGroupEventIsEmitted() throws Exception {

        eventCreationHandler.process(EVENTINPUT, LOCATION_GROUP);

        verify(kafkaMessageSender, times(1)).sendMessage(any());
    }

    @Test
    public void testEventSenderIfEventAttributesAreValid() throws Exception {

        final LocationGroupsEvent locationGroupsEvent = eventCreationHandler.buildEvent(EVENTINPUT, LOCATION_GROUP);
        assertEquals(ID, locationGroupsEvent.getId());
        assertNotNull(locationGroupsEvent.getData());
        assertEquals(DEFAULT_LOCATION_ID, locationGroupsEvent.getData().getLocationId());
        assertEquals(DEFAULT_IDOC_NO, locationGroupsEvent.getIdoc());
    }
}
