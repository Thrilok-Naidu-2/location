package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.persistence.LocationTimes;
import com.marksandspencer.extractor.domain.persistence.OperationalTimesSchedule;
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
public class LocationTimesUpdateHandler {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    private static final String MDC_KEY_LOCATION_ID = "locationId";

    private final LocationTimesRepository locationTimesRepository;

    @Autowired
    public LocationTimesUpdateHandler(final LocationTimesRepository locationTimesRepository) {
        this.locationTimesRepository = locationTimesRepository;
    }

    public void processLocationTimes(List<LocationTimes> allLocationTimes) {
        if (allLocationTimes == null) {
            return;
        }

        allLocationTimes.forEach(this::processLocationTimes);
    }

    private void processLocationTimes(LocationTimes locationTimes) {
        try {
            MDC.put(MDC_KEY_LOCATION_ID, locationTimes.getLocationId());

            logger.debug("Processing location times for location.");

            processTradingHours(locationTimes);

        } catch (Exception e) {
            logger.error("Error while processing location times for location.", e);
            //Continue processing for other locations
        } finally {
            MDC.remove(MDC_KEY_LOCATION_ID);
        }
    }

    /**
     * Note: The current implementation can have race condition with other type of (future) time updates if they are processed in different threads.
     * When that requirement comes this method (or the whole class) needs to be refactored accordingly.
     */
    private void processTradingHours(LocationTimes locationTimes) {

        LocationTimes existingLocationTimes = locationTimesRepository
                .findById(locationTimes.getLocationId())
                .orElse(null);

        if (existingLocationTimes == null) {
            logger.debug("Location times does not exist yet.");

            saveLocationTimes(locationTimes);
        } else {
            logger.debug("Location times already exists.");

            OperationalTimesSchedule newTradingHours = locationTimes.getTradingHours();

            Instant newTimestamp = newTradingHours != null ? newTradingHours.getLastUpdatedSource() : null;

            OperationalTimesSchedule existingTradingHours = existingLocationTimes.getTradingHours();

            Instant existingTimestamp = existingTradingHours != null ? existingTradingHours.getLastUpdatedSource() : null;

            if (isMoreRecentOrSameAsExisting(newTimestamp, existingTimestamp)) {
                logger.debug("Updating trading hours for existing location times.");

                //In the future, the existing location times can have already different type of times set, therefore we set and save the trading hours on that document.
                existingLocationTimes.setTradingHours(newTradingHours);

                saveLocationTimes(existingLocationTimes);
            } else {
                logger.debug("Trading hours are not the most recent. Ignoring.");
            }
        }
    }

    private boolean isMoreRecentOrSameAsExisting(Instant newTimestamp, Instant existingTimestamp) {

        if (existingTimestamp == null) {
            logger.warn("No last updated timestamp was found for existing location times.");
            return true;
        }

        if (newTimestamp == null) {
            logger.warn("No last updated timestamp was found for new location times.");
            return false;
        }

        int cmp = newTimestamp.compareTo(existingTimestamp);

        if (cmp == 0 ) {
            logger.debug("Duplicate message. Overwriting.");
        }

        return cmp >= 0;
    }

    private void saveLocationTimes(LocationTimes locationTimes) {
        logger.info("Saving location times for location.");

        locationTimesRepository.save(locationTimes);
    }

}
