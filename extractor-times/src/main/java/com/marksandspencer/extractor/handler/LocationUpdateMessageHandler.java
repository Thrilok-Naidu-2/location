package com.marksandspencer.extractor.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;
import com.marksandspencer.extractor.domain.event.EventMetaData;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.domain.event.LocationUpdateEvent;
import com.marksandspencer.extractor.repository.LocationRepository;

import com.marksandspencer.location.service.EventHubService;

import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by c2072347 on 07/04/2017.
 */

@Component
public class LocationUpdateMessageHandler {

    Logger logger = LoggerFactory.getLogger(LocationUpdateMessageHandler.class);

    private static final String UPDATE_EVENT_TYPE = "location update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private EventHubService eventHubService;

    public static final String pathToResource = "/api/locations/";

    public static final String version = "v1/";

    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    public void processMessageIfMoreRecentOrSameAsExisting(final Location location, final Location existingLocation) {
        if (locationIsMoreRecentOrSameAsLocation(location, existingLocation)) {
            processMessage(location, existingLocation);
        } else {
            logger.info("Location not most recent Ignoring");
        }
    }

    private boolean locationIsMoreRecentOrSameAsLocation(final Location location, final Location comparisonLocation) {
        final Instant locationLastUpdatedTimestamp = location.getLastUpdatedTimestamp();
        final Instant comparisonLocationLastUpdatedTimestamp = comparisonLocation.getLastUpdatedTimestamp();
        final int cmp = locationLastUpdatedTimestamp.compareTo(comparisonLocationLastUpdatedTimestamp);
        if (cmp == 0 ) {
            logger.info("Duplicate location. Overwriting");
        }

        return comparisonLocationLastUpdatedTimestamp == null || (locationLastUpdatedTimestamp != null
                && cmp >= 0 );

    }

    private void processMessage(final Location location, final Location existingLocation) {
        locationRepository.save(location);
        final LocationUpdateEvent event = buildUpdateEvent(location, existingLocation);
        if (event.getEventMetaData() != null
                && event.getEventMetaData().getChangedAttributes() != null
                && event.getEventMetaData().getChangedAttributes().size() > 0) {
            emitUpdateEvent(event);
        }
    }

    public LocationUpdateEvent buildUpdateEvent(final Location location , final Location existingLocation) {
        final LocationUpdateEvent event = new LocationUpdateEvent();
        event.setEventTime(generateEventTime());
        event.setEventType(UPDATE_EVENT_TYPE);

        final EventMetaData eventMetaData = new EventMetaData();
        eventMetaData.setEventMessage(UPDATE_EVENT_MESSAGE);
        eventMetaData.setLocationId(location.getLocationId());
        final Map changedAttributes = buildChangedAttributes(location, existingLocation);
        eventMetaData.setChangedAttributes(changedAttributes);
        event.setUrl(generateUri(location));
        event.setEventHash(generateEventHash(changedAttributes));
        event.setEventMetaData(eventMetaData);
        return event;
    }

    private void emitUpdateEvent(final LocationUpdateEvent event) {
        final ObjectMapper mapper = new ObjectMapper();
        try {
            final ObjectNode objectNode = mapper.createObjectNode();
            objectNode.set("event" , new POJONode(event));
            final String eventString = mapper.writeValueAsString(objectNode);
//            eventHubService.sendEvent(eventString);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private Map buildChangedAttributes(final Location location, final Location existingLocation) {
        final Map changedAttributes = new HashMap();
        final Diff diff = findDelta(location, existingLocation);
        for (Change change : diff.getChanges()) {
            if (change instanceof ValueChange) {
                final ValueChange valueChange = (ValueChange) change;
                changedAttributes.put(valueChange.getPropertyName(), valueChange.getRight());
            }
        }
        return changedAttributes;
    }

    private String generateEventTime() {
        final long timeinMillis = System.currentTimeMillis();
        return Long.toString(timeinMillis);
    }

    private String generateEventHash(final Map changedAttributes) {
        return Integer.toHexString(changedAttributes.hashCode() % Integer.MAX_VALUE);
    }

    private Diff findDelta(final Location location, final Location existingLocation) {
        final Javers javers = JaversBuilder.javers().build();
        final Diff diff = javers.compare(existingLocation, location);
        return diff;
    }

    private String generateUri(final Location location) {
        final String apiKey = baseUrl + pathToResource + version + location.getLocationId();
        return apiKey;
    }

    public LocationRepository getLocationRepository() {
        return locationRepository;
    }

    public void setLocationRepository(final LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    public EventHubService getEventHubService() {
        return eventHubService;
    }

    public void setEventHubService(final EventHubService eventHubService) {
        this.eventHubService = eventHubService;
    }
}
