package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.RawLocationGroupsEvent;
import com.marksandspencer.extractor.factory.events.LocationGroupsInputEventFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

public class LocationGroupsHandlerTest {

    private static final RawLocationGroupsEvent EVENTINPUT = LocationGroupsInputEventFactory.buildInputEvent();


    private final EventCreationHandler eventCreationHandler = mock(EventCreationHandler.class);


    private final LocationGroupsHandler locationGroupsHandler = new LocationGroupsHandler();


    @BeforeEach
    public void before() {
        locationGroupsHandler.setEventCreationHandler(eventCreationHandler);
    }

    @Test
    public void testHandlerIfLocationGroupsEventHandlerIsInvoked() throws Exception {

        //System.out.println("LocationGroups in test -------------------------" + locationGroupsHandler);

        locationGroupsHandler.processLocationGroups(EVENTINPUT);

        verify(eventCreationHandler, times(1)).process(any(), any());
    }

}
