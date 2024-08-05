package com.marksandspencer.extractor.handler;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.POJONode;
import com.marksandspencer.extractor.configuration.LocationConfig;
import com.marksandspencer.extractor.domain.event.EventMetaData;
import com.marksandspencer.extractor.domain.event.LocationUpdateEvent;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.repository.LocationRepository;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Change;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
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

    private LocationConfig locationConfig;

    @Autowired
    private ObjectMapper mapper;

    public static final String PATH_TO_RESOURCE = "/api/locations/";

    public static final String VERSION = "v1/";

    public static final String LOCATION_SAVE = "New Location saved successfully";

    @Value("${kafka.handler.baseProductUrl}")
    private String baseUrl;

    public LocationUpdateMessageHandler(LocationConfig locationConfig) {
        this.locationConfig = locationConfig;
    }

    public void processMessageIfMoreRecentOrSameAsExisting(final Location location, final Location existingLocation) {
        if (locationIsMoreRecentOrSameAsLocation(location, existingLocation)) {
            processMessage(location, existingLocation);
        } else {
            logger.debug("Location not most recent Ignoring");
        }
    }

    private boolean locationIsMoreRecentOrSameAsLocation(final Location location, final Location comparisonLocation) {
        final Instant locationLastUpdatedSource = location.getLastUpdatedSource();
        final Instant comparisonLocationLastUpdatedSource = comparisonLocation.getLastUpdatedSource();

        if (comparisonLocationLastUpdatedSource == null) {
            logger.warn("No last updated timestamp was found for existing location.");
            return true;
        }

        if (locationLastUpdatedSource == null) {
            logger.warn("No last updated timestamp was found for new location.");
            return false;
        }

        final int cmp = locationLastUpdatedSource.compareTo(comparisonLocationLastUpdatedSource);
        if (cmp == 0 ) {
            logger.debug("Duplicate location. Overwriting");
        }

        return cmp >= 0;
    }

    private void processMessage(final Location location, final Location existingLocation) {
        logger.debug("Saving location.");
        locationRepository.save(location);
        logger.info("Existing Location updated successfully");

        logger.debug("Processing events for location.");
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
        try {
            final ObjectNode objectNode = mapper.createObjectNode();
            objectNode.set("event" , new POJONode(event));
            final String eventString = mapper.writeValueAsString(objectNode);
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
        final String apiKey = baseUrl + PATH_TO_RESOURCE + VERSION + location.getLocationId();
        return apiKey;
    }

    public LocationRepository getLocationRepository() {
        return locationRepository;
    }

    public void setLocationRepository(final LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    public void processLocations(final List<Location> locationList) {
        if (locationList == null) {
            return;
        }

        locationList.forEach(this::processLocation);
    }

    private void processLocation(final Location location) {
        try {
            MDC.put("locationId", location.getLocationId());
            if (locationConfig.getSaleOrgIdsToIgnoreForSiteIdValidation().contains(location.getSalesOrganisation()) || locationConfig.getLocationTypeToIgnoreForSiteIdValidation().contains(location.getLocationType())) {
                final Location existingLocation = locationRepository.findBySapSiteCode(location.getSapSiteCode());
                if (existingLocation != null ) {
                    if (existingLocation.getLocationId().equals(location.getLocationId())) {
                        logger.debug("Location already exists");
                        processMessageIfMoreRecentOrSameAsExisting(location, existingLocation);
                        logger.info("Location updated successfully");
                    } else {
                        logger.warn("GLN of site {} updated from {} to {}, which may break downstream systems", existingLocation.getSapSiteCode(), existingLocation.getLocationId(), location.getLocationId());
                        locationRepository.deleteById(existingLocation.getLocationId());
                        logger.info("Existing Location deleted");
                        locationRepository.save(location);
                        logger.info(LOCATION_SAVE);
                    }
                } else {
                    logger.debug("Location does not exist yet");
                    locationRepository.save(location);
                    logger.info(LOCATION_SAVE);
                }
            } else {
                final Location existingLocation = locationRepository.findByLocationId(location.getLocationId());
                if (existingLocation == null) {
                    logger.debug("Location does not exist yet");
                    locationRepository.save(location);
                    logger.info(LOCATION_SAVE);
                } else {
                    logger.debug("Location already exists");
                    processMessageIfMoreRecentOrSameAsExisting(location, existingLocation);
                    logger.info("Location updated successfully");
                }
            }
        } catch (Exception e) {
            logger.error("Error while processing location times for location.", e);
            //Continue processing for other locations
        } finally {
            MDC.remove("locationId");
        }
    }
}
