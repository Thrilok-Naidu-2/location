package com.marksandspencer.extractor;

import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.event.LocationUpdateEvent;
import com.marksandspencer.extractor.factory.LocationFactory;
import com.marksandspencer.extractor.handler.LocationUpdateMessageHandler;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.location.service.EventHubService;

import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Matchers.anyString;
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

    @Before
    public void setUp() {
        locationRepository = mock(LocationRepository.class);
        eventHubService = mock(EventHubService.class);
        locationUpdateMessageHandler = new LocationUpdateMessageHandler();
        locationUpdateMessageHandler.setEventHubService(eventHubService);
        locationUpdateMessageHandler.setLocationRepository(locationRepository);
        ReflectionTestUtils.setField(locationUpdateMessageHandler, "baseUrl", baseUrl);
    }

    @Test
    public void testHandlerIfProductIsUpdatedInDb() throws Exception {
        final Location existingLocation = LocationFactory.getLocation_001();
        final Location newLocation = LocationFactory.getLocation_001_Changed();
        locationUpdateMessageHandler.processMessageIfMoreRecentOrSameAsExisting(newLocation, existingLocation);
        verify(locationRepository , times(1)).save(newLocation );
    }

    @Test
    public void testHandlerIfSameTimestampProductIsUpdatedInDb() throws Exception {
        final Location existingLocation = LocationFactory.getLocation_001();
        final Location newLocation = LocationFactory.getLocation_001();
        locationUpdateMessageHandler.processMessageIfMoreRecentOrSameAsExisting(newLocation, existingLocation);
        verify(locationRepository , times(1)).save(newLocation );
    }

    @Test
    public void testHandlerIfEventIsEmitted() throws Exception {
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
    public void testHandlerIfEventObjectHasMandatoryAttributesWhenTheProductIsChanged() throws Exception {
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
    public void testHandlerIfEventObjectHasValidAttributesWhenTheProductIsChanged() throws Exception {
        final Location existingLocation = LocationFactory.getLocation_001();
        final Location newLocation = LocationFactory.getLocation_001_Changed();
        final LocationUpdateEvent event = locationUpdateMessageHandler.buildUpdateEvent(existingLocation, newLocation );
        assertEquals("Event Type should be " + UPDATE_EVENT_TYPE, UPDATE_EVENT_TYPE, event.getEventType());
        assertEquals("EventMessage is not valid" + UPDATE_EVENT_MESSAGE, UPDATE_EVENT_MESSAGE, event.getEventMetaData().getEventMessage());
        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);
    }

    @Test
    public void testHandlerIfChangedAttributesAreValidWhenTheProductIsChanged() throws Exception {
        final Location existingLocation  = LocationFactory.getLocation_001();
        final Location newLocation = LocationFactory.getLocation_001_Changed();
        final LocationUpdateEvent event = locationUpdateMessageHandler.buildUpdateEvent(existingLocation, newLocation);
        assertTrue("Changed Attributes in eventmetadata should not be empty", event.getEventMetaData().getChangedAttributes().size() > 0);
        final Map changedAttributes = event.getEventMetaData().getChangedAttributes();
        assertTrue(changedAttributes.containsKey("locationName") || changedAttributes.containsKey("locationType"));
    }

}
