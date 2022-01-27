package com.marksandspencer.extractor;

import com.marksandspencer.extractor.configuration.LocationConfig;
import com.marksandspencer.extractor.domain.event.LocationUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.factory.LocationFactory;
import com.marksandspencer.extractor.handler.LocationUpdateMessageHandler;
import com.marksandspencer.extractor.repository.LocationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Created by c2072347 on 21/04/2017.
 */

public class LocationUpdateHandlerTest {

    private static final String UPDATE_EVENT_TYPE = "location update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    private static final String baseUrl = "location-service.dev.platform.mnscorp.net";

    private LocationRepository locationRepository;

    private LocationUpdateMessageHandler locationUpdateMessageHandler;

    private static final List<String> SALE_ORG_IDS_TO_IGNORE_FOR_SITE_VALIDATION = Arrays.asList("6061");

    private LocationConfig locationConfig;

    @BeforeEach
    public void setUp() {
        locationRepository = mock(LocationRepository.class);
        locationConfig = mock(LocationConfig.class);
        locationUpdateMessageHandler = new LocationUpdateMessageHandler(locationConfig);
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
    public void testHandlerIfNewGLNIsUpdatedInDb() {
        when(locationConfig.getSaleOrgIdsToIgnoreForSiteIdValidation()).thenReturn(SALE_ORG_IDS_TO_IGNORE_FOR_SITE_VALIDATION);

        final Location existingLocation = LocationFactory.getLocation_6061();
        final Location newLocation = LocationFactory.getNewLocation_6061();
        when(locationRepository.findBySapSiteCode("01")).thenReturn(existingLocation);
        when(locationRepository.findByLocationId("002")).thenReturn(newLocation);
        List<Location> locList = new ArrayList<>();
        locList.add(existingLocation);
        locList.add(newLocation);
        locationUpdateMessageHandler.processLocations(locList);
        verify(locationRepository , times(2)).save(any());
    }

    @Test
    public void testHandlerIfOldGLNIsRemovedInDb() {
        when(locationConfig.getSaleOrgIdsToIgnoreForSiteIdValidation()).thenReturn(SALE_ORG_IDS_TO_IGNORE_FOR_SITE_VALIDATION);
        final Location existingLocation = LocationFactory.getLocation_6061();
        final Location newLocation = LocationFactory.getNewLocation_6061();
        when(locationRepository.findBySapSiteCode("01")).thenReturn(existingLocation);
        when(locationRepository.findByLocationId("002")).thenReturn(newLocation);
        List<Location> locList = new ArrayList<>();
        locList.add(existingLocation);
        locList.add(newLocation);
        locationUpdateMessageHandler.processLocations(locList);
        verify(locationRepository , times(1)).deleteById(existingLocation.getLocationId());
    }

    @Test
    public void testHandlerNewGLNinDb() {
        when(locationConfig.getSaleOrgIdsToIgnoreForSiteIdValidation()).thenReturn(SALE_ORG_IDS_TO_IGNORE_FOR_SITE_VALIDATION);
        final Location existingLocation = LocationFactory.getLocation_6061();
        List<Location> locList = new ArrayList<>();
        locList.add(existingLocation);
        locationUpdateMessageHandler.processLocations(locList);
        verify(locationRepository , times(1)).save(any());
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
