package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.LocationTimes;
import com.marksandspencer.extractor.repository.LocationTimesRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

/**
 * Note: It manages location times an-bloc as if it has only trading hours since this is the current requirement only.
 * It needs to be refactored to be able to manage the update of different kind of time information separately once those are received from different sources.
 */
@Component
public class LocationTimesUpdateMessageHandler {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private static final String MDC_KEY_LOCATION_ID = "locationId";

    @Autowired
    private LocationTimesRepository locationTimesRepository;

    public void processLocationTimes(List<LocationTimes> allLocationTimes) {
        if (allLocationTimes == null) {
            return;
        }

        allLocationTimes.forEach(this::processLocationTimes);
    }

    private void processLocationTimes(LocationTimes locationTimes) {
        try {
            MDC.put(MDC_KEY_LOCATION_ID, locationTimes.getLocationId());

            logger.info("Processing location times for location.");

            LocationTimes existingLocation = locationTimesRepository.findOne(locationTimes.getLocationId());

            if (existingLocation != null) {
                logger.info("Location already exists");

                processMessageIfMoreRecentOrSameAsExisting(locationTimes, existingLocation);
            } else {
                logger.info("Location does not exist yet");

                processMessage(locationTimes);
            }
        } catch (Exception e) {
            logger.error("Error while processing location.", e);
            //Continue processing for other locations
        } finally {
            MDC.remove(MDC_KEY_LOCATION_ID);
        }
    }

    private void processMessageIfMoreRecentOrSameAsExisting(LocationTimes newLocationTimes, LocationTimes existingLocationTimes) {
        if (isMoreRecentOrSameAsExisting(newLocationTimes, existingLocationTimes)) {
            processMessage(newLocationTimes);
        } else {
            logger.info("Location times are not the most recent. Ignoring.");
        }
    }

    private boolean isMoreRecentOrSameAsExisting(LocationTimes newLocationTimes, LocationTimes existingLocationTimes) {
        Instant existingTimestamp = existingLocationTimes.getLastUpdated();

        if (existingTimestamp == null) {
            logger.warn("No last updated timestamp was found for existing location times.");
            return true;
        }

        Instant newTimestamp = newLocationTimes.getLastUpdated();

        if (newTimestamp == null) {
            logger.warn("No last updated timestamp was found for new location times.");
            return false;
        }

        int cmp = newTimestamp.compareTo(existingTimestamp);

        if (cmp == 0 ) {
            logger.info("Duplicate message. Overwriting.");
        }

        return cmp >= 0;
    }

    private void processMessage(LocationTimes locationTimes) {
        logger.info("Saving location times for location.");

        locationTimesRepository.save(locationTimes);
    }

}
