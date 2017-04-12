package com.marksandspencer.location.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;
import com.marksandspencer.location.configuration.LocationConfig;
import com.marksandspencer.location.domain.EventMetaData;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationUpdateEvent;
import com.marksandspencer.location.domain.environment.ServerInfo;
import com.marksandspencer.location.service.EventHubService;
import com.marksandspencer.location.service.LocationService;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by c2072347 on 07/04/2017.
 */

@Component
public class LocationUpdateMessageHandler {

    private static final String UPDATE_EVENT_TYPE = "product update";

    private static final String UPDATE_EVENT_MESSAGE = "changed attributes";

    @Autowired
    private LocationService locationService;

    @Autowired
    private EventHubService eventHubService;

    @Autowired
    private LocationConfig locationConfig;

    public static final String pathToResource = "/api/locations/";

    public static final String version = "v1/";


    @Autowired
    private ServerInfo serverInfo;

    public void processMessage(final Location location, final Location existingLocation) {

        locationService.updateLocation(location);

        final LocationUpdateEvent event = buildUpdateEvent(location, existingLocation);
        emitUpdateEvent(event);
    }

    private Diff findDelta(final Location location, final Location existingLocation) {
        final Javers javers = JaversBuilder.javers().build();
        final Diff diff = javers.compare(existingLocation, location);
        System.out.println(diff);
        return diff;
    }

    private LocationUpdateEvent buildUpdateEvent(final Location location , final Location existingLocation) {
        final LocationUpdateEvent event = new LocationUpdateEvent();
        event.setEventTime(generateEventTime());
        event.setEventType(UPDATE_EVENT_TYPE);

        final EventMetaData eventMetaData = new EventMetaData();
        eventMetaData.setEventMessage(UPDATE_EVENT_MESSAGE);
        eventMetaData.setLocationId(location.getLocationId());
        final Map changedAttributes = new HashMap();

        final Diff diff = findDelta(location, existingLocation);
        for (Change change : diff.getChanges()) {
            if (change instanceof ValueChange) {
                final ValueChange valueChange = (ValueChange) change;
                changedAttributes.put(valueChange.getPropertyName(), valueChange.getRight());
            }
        }

        eventMetaData.setChangedAttributes(changedAttributes);
        event.setUrl(generateUri(location));
        event.setEventHash(generateEventHash(changedAttributes));
        event.setEventMetaData(eventMetaData);
        return event;

    }

    private String generateEventTime() {
        final long timeinMillis = System.currentTimeMillis();
        return Long.toString(timeinMillis);
    }

    private String generateEventHash(final Map changedAttributes) {
        return Integer.toHexString(changedAttributes.hashCode() % Integer.MAX_VALUE);

    }

    private void emitUpdateEvent(final LocationUpdateEvent event) {

        final ObjectMapper mapper = new ObjectMapper();
        try {

            final ObjectNode objectNode = mapper.createObjectNode();
            objectNode.set("event" , new POJONode(event));

            final String eventString = mapper.writeValueAsString(objectNode);
            eventHubService.sendEvent(eventString);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private String generateUri(final Location location) {
        final String apiKey = locationConfig.getEndpoint() + ":" + serverInfo.getPort() + pathToResource + version + location.getLocationId();
        return apiKey;
    }
}
