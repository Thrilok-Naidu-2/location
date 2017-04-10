package com.marksandspencer.location.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.location.domain.EventMetaData;
import com.marksandspencer.location.domain.Location;
import com.marksandspencer.location.domain.LocationUpdateEvent;
import com.marksandspencer.location.service.EventHubService;
import com.marksandspencer.location.service.LocationService;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ReferenceChange;
import org.javers.core.diff.changetype.ValueChange;
import org.javers.core.diff.changetype.container.ValueAdded;
import org.javers.core.diff.changetype.container.ValueRemoved;
import org.javers.core.diff.changetype.container.ElementValueChange;
import org.javers.core.diff.changetype.container.ListChange;
import org.javers.core.diff.changetype.container.ContainerElementChange;

import org.javers.core.metamodel.object.GlobalId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


import java.util.HashMap;
import java.util.Map;

/**
 * Created by c2072347 on 07/04/2017.
 */

@Component
public class LocationUpdateMessageHandler {
    @Autowired
    private LocationService locationService;

    @Autowired
    private EventHubService eventHubService;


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
        event.setEventHash("hash");
        event.setEventTime("10392039203");
        event.setEventType("Update");

        final EventMetaData eventMetaData = new EventMetaData();
        eventMetaData.setEventMessage("Changed attributes");
        eventMetaData.setLocationId(location.getLocationId());
        final Map changedAttributes = new HashMap();
        final Diff diff = findDelta(location, existingLocation);
        for (Change change : diff.getChanges()) {

            final GlobalId globalId = change.getAffectedGlobalId();

            if (change instanceof ValueChange) {
                final ValueChange valueChange = (ValueChange) change;
                changedAttributes.put(valueChange.getPropertyName(), valueChange.getRight());
            }

            if (change instanceof ListChange) {
                final ListChange listChange = (ListChange) change;
                final String propertyName = listChange.getPropertyName();
                Object newValue = null;
                for (ContainerElementChange containerChange : listChange.getChanges()) {
                    if (containerChange instanceof ElementValueChange) {
                        newValue = ((ElementValueChange) containerChange).getRightValue();
                    }

                    if (containerChange instanceof ValueAdded) {
                        newValue = ((ValueAdded) containerChange).getAddedValue();
                    }

                    if (containerChange instanceof ValueRemoved) {
                        newValue = ((ValueRemoved) containerChange).getRemovedValue();
                    }

                    if (newValue != null) {
                        changedAttributes.put(propertyName, newValue);
                    }
                }

            }

            if (change instanceof ReferenceChange) {
                final ReferenceChange referenceChange = (ReferenceChange) change;
                changedAttributes.put(referenceChange.getPropertyName() , referenceChange.getRight() );
            }
        }



        eventMetaData.setChangedAttributes(changedAttributes);
        event.setEventMetaData(eventMetaData);
        return event;

    }

    private void emitUpdateEvent(final LocationUpdateEvent event) {

        final ObjectMapper mapper = new ObjectMapper();
        try {
            final String eventString = mapper.writeValueAsString(event);
            eventHubService.sendEvent(eventString);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
