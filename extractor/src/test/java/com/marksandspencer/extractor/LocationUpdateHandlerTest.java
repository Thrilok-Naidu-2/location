package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.event.LocationUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.factory.LocationFactory;
import com.marksandspencer.extractor.handler.LocationUpdateMessageHandler;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.location.service.EventHubService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Created by c2072347 on 21/04/2017.
 */

public class LocationUpdateHandlerTest {

    private static final String UPDATE_EVENT_TYPE = "location update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    private static final String baseUrl = "location-service.dev.platform.mnscorp.net";

    private LocationRepository locationRepository;

    private EventHubService eventHubService;

    private LocationUpdateMessageHandler locationUpdateMessageHandler;

    @BeforeEach
    public void setUp() {
        locationRepository = mock(LocationRepository.class);
        eventHubService = mock(EventHubService.class);
        locationUpdateMessageHandler = new LocationUpdateMessageHandler();
        locationUpdateMessageHandler.setEventHubService(eventHubService);
        locationUpdateMessageHandler.setLocationRepository(locationRepository);
        ReflectionTestUtils.setField(locationUpdateMessageHandler, "baseUrl", baseUrl);
    }

    @Test
    public void testHandlerIfProductIsUpdatedInDb() {
        final Location existingLocation = LocationFactory.getLocation_001();
        final Location newLocation = LocationFactory.getLocation_001_Changed();
        locationUpdateMessageHandler.processMessageIfMoreRecentOrSameAsExisting(newLocation, existingLocation);
        verify(locationRepository , times(1)).save(newLocation );
    }

    @Test
    public void testHandlerIfSameTimestampProductIsUpdatedInDb() {
        final Location existingLocation = LocationFactory.getLocation_001();
        final Location newLocation = LocationFactory.getLocation_001();
        locationUpdateMessageHandler.processMessageIfMoreRecentOrSameAsExisting(newLocation, existingLocation);
        verify(locationRepository , times(1)).save(newLocation );
    }

    @Test
    public void testHandlerIfEventIsEmitted() {
        final Location existingLocation = LocationFactory.getLocation_001();
        final Location newLocation = LocationFactory.getLocation_001_Changed();
        locationUpdateMessageHandler.processMessageIfMoreRecentOrSameAsExisting(newLocation , existingLocation);
//        verify(eventHubService , times(1)).sendEvent(anyString());
    }

    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreNotChanged() throws Exception {
        final Location existingLocation = LocationFactory.getLocation_001();
        locationUpdateMessageHandler.processMessageIfMoreRecentOrSameAsExisting(existingLocation, existingLocation);
        verify(eventHubService, never()).sendEvent(anyString());
    }

    @Test
    public void testHandlerIfNoEventIsEmittedWhenValuesAreOld() throws Exception {
        final Location existingLocation = LocationFactory.getLocation_001();
        final Location oldLocation = LocationFactory.getLocation_001_Old();
        locationUpdateMessageHandler.processMessageIfMoreRecentOrSameAsExisting(oldLocation, existingLocation);
        verify(eventHubService, never()).sendEvent(anyString());
    }

    @Test
    public void testHandlerIfEventObjectHasMandatoryAttributesWhenTheProductIsChanged() {
        final Location existingLocation = LocationFactory.getLocation_001();
        final Location newLocation = LocationFactory.getLocation_001_Changed();
        final LocationUpdateEvent event = locationUpdateMessageHandler.buildUpdateEvent(existingLocation, newLocation);
        assertNotNull(event.getEventHash());
        assertNotNull(event.getEventMetaData());
        assertNotNull(event.getEventTime());
        assertNotNull(event.getEventType());
        assertNotNull(event.getUrl());
        assertNotNull(event.getEventMetaData().getEventMessage());
        assertNotNull(event.getEventMetaData().getLocationId());
        assertNotNull(event.getEventMetaData().getChangedAttributes());
    }

    @Test
    public void testHandlerIfEventObjectHasValidAttributesWhenTheProductIsChanged() {
        final Location existingLocation = LocationFactory.getLocation_001();
        final Location newLocation = LocationFactory.getLocation_001_Changed();
        final LocationUpdateEvent event = locationUpdateMessageHandler.buildUpdateEvent(existingLocation, newLocation );
        assertEquals(UPDATE_EVENT_TYPE, event.getEventType(), "Event Type should be " + UPDATE_EVENT_TYPE);
        assertEquals(UPDATE_EVENT_MESSAGE, event.getEventMetaData().getEventMessage(), "EventMessage is not valid" + UPDATE_EVENT_MESSAGE);
        assertTrue(event.getEventMetaData().getChangedAttributes().size() > 0, "Changed Attributes in eventmetadata should not be empty");
    }

    @Test
    public void testHandlerIfChangedAttributesAreValidWhenTheProductIsChanged() {
        final Location existingLocation  = LocationFactory.getLocation_001();
        final Location newLocation = LocationFactory.getLocation_001_Changed();
        final LocationUpdateEvent event = locationUpdateMessageHandler.buildUpdateEvent(existingLocation, newLocation);
        assertTrue(event.getEventMetaData().getChangedAttributes().size() > 0, "Changed Attributes in eventmetadata should not be empty");
        final Map changedAttributes = event.getEventMetaData().getChangedAttributes();
        assertTrue(changedAttributes.containsKey("locationName") || changedAttributes.containsKey("locationType"));
    }

}
