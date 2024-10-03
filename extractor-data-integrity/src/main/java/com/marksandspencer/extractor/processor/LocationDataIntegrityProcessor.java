package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.configuration.ApplicationConfig;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvent;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.kafka.ksql.LocationEventKsqlRepo;
import com.marksandspencer.extractor.kafka.ksql.LocationTimesEventKsqlRepo;
import com.marksandspencer.extractor.repository.FilteredLocationEventRepository;
import com.marksandspencer.extractor.repository.LocationRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Qualifier("LocationDataIntegrityProcessor")
public class LocationDataIntegrityProcessor implements DataIntegrityProcessor {

    @Autowired
    LocationRepository locationRepository;

    @Autowired
    ApplicationConfig applicationConfig;

    @Autowired
    LocationEventKsqlRepo locationEventKsqlRepo;

    @Autowired
    LocationTimesEventKsqlRepo locationTimesEventKsqlRepo;

    @Autowired
    FilteredLocationEventRepository filteredLocationEventRepository;

    public LocationDataIntegrityProcessor(LocationRepository locationRepository, LocationEventKsqlRepo locationEventKsqlRepo, LocationTimesEventKsqlRepo locationTimesEventKsqlRepo, FilteredLocationEventRepository filteredLocationEventRepository, ApplicationConfig applicationConfig) {
        this.locationRepository = locationRepository;
        this.locationEventKsqlRepo = locationEventKsqlRepo;
        this.locationTimesEventKsqlRepo = locationTimesEventKsqlRepo;
        this.filteredLocationEventRepository = filteredLocationEventRepository;
        this.applicationConfig = applicationConfig;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final String SAP_SITE_INVALID_GLN = "Found invalid GLN for the SapSiteCode";


    /**
     * For Location Interface, location id and sap site code will be fetched from Mongo and compared with I0882 data.
     */
    @Override
    public DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();

        final List<Location> fullLocationList = locationRepository.findLocationByLastUpdatedSourceBetween(startTime, endTime);
        logger.info("Count of location updated for date range {}", fullLocationList.size());

        reconcileLocationId(mdInterface, startTime, endTime, dataIntegrityResult);
        logger.debug("Completed reconcileLocationId");
        reconcileSapSiteCode(mdInterface, startTime, endTime, dataIntegrityResult);
        logger.debug("Completed reconcileSapSiteCode");

        return dataIntegrityResult;

    }

    /**
     * Below method compare Location Id of SAP and DB and store the delta in Reconciliation DB.
     */
    private void reconcileLocationId(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {

        final List<String> locationIdFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getLocationCode() != null).map(item -> item.getLocationCode()).distinct().collect(Collectors.toList());
        logger.debug("locationIdFromSap.. {}", locationIdFromSap.size());
        final List<Location> locationIdWithSapSiteCode = locationRepository.findLocationByLastUpdatedSourceBetween(startTime, endTime);
        logger.debug("locationIdWithSapSiteCode.. {}", locationIdWithSapSiteCode.size());

        List<String> additionalLocationsInSap = new ArrayList<>();
        List<String> additionalLocationsInMongo = new ArrayList<>();

        for (String locationId : locationIdFromSap) {
            logger.debug("locationIdFromSap one by one .. {}", locationId);
        }
        for (Location locationSapId : locationIdWithSapSiteCode) {
            logger.debug("locationIdWithSapSiteCode one by one .. {}", locationSapId.getLocationId());
        }

        for (String locationId : locationIdFromSap) {
            logger.debug("locationIdFromSap one by one .. {}", locationId);
        }
        for (Location locationSapId : locationIdWithSapSiteCode) {
            logger.debug("locationIdWithSapSiteCode one by one .. {}", locationSapId.getLocationId());
        }
        if (!locationIdWithSapSiteCode.isEmpty()) {
            final List<String> locationIdFromMongo = locationIdWithSapSiteCode.stream().map(item -> item.getLocationId()).distinct().collect(Collectors.toList());
            logger.debug("locationIdFromMongo.. {}", locationIdFromMongo.size());
            dataIntegrityResult.setLocationCountInSap(locationIdFromSap.size());
            dataIntegrityResult.setLocationCountInMongo(locationIdFromMongo.size());
            if (!locationIdFromMongo.isEmpty() && !locationIdFromSap.isEmpty()) {
                logger.debug("Setting location additional counts");
                additionalLocationsInSap = (List<String>) CollectionUtils.subtract(locationIdFromSap, locationIdFromMongo);
                additionalLocationsInMongo = (List<String>) CollectionUtils.subtract(locationIdFromMongo, locationIdFromSap);

            }
        }

        if ((applicationConfig.isShouldEnableTimesEventStreamRecon())) {
            long windowStart = startTime.toEpochMilli();
            long windowEnd = endTime.toEpochMilli();
            List<String> streamData = locationTimesEventKsqlRepo.getLocationTimesFullDocEvents(windowStart, windowEnd);
            logger.debug("streamData:: {}", streamData);
            List<String> missingLocationTimesEvents = new ArrayList<>();
            List<FilteredLocationEvent> filteredLocationEventsList = new ArrayList<>();
            filteredLocationEventsList = filteredLocationEventRepository.findLocationByLastUpdatedBetween(startTime, endTime);
            logger.debug("filteredLocationTimesEvents {}", filteredLocationEventsList);
            missingLocationTimesEvents = retrieveMissingLocationTimesEventsInEs(locationIdFromSap, streamData, filteredLocationEventsList);
            logger.debug("missingLocationTimesEvents {}", missingLocationTimesEvents);
            dataIntegrityResult.setMissingLocationTimesEvents(missingLocationTimesEvents);

        }
        logger.debug("additionalLocationsInSap {}", additionalLocationsInSap);
        logger.debug("additionalLocationsInMongo {}", additionalLocationsInMongo);
        dataIntegrityResult.setAdditionalLocationsInSap(additionalLocationsInSap);
        dataIntegrityResult.setAdditionalLocationsInMongo(additionalLocationsInMongo);
    }

    /**
     * Below method compare Sap Site Code of SAP and DB and store the delta in Reconciliation DB.
     */
    private void reconcileSapSiteCode(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {

        final List<String> sapSiteCodeFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getSite() != null).map(item -> item.getSite()).distinct().collect(Collectors.toList());
        logger.debug("sapSiteCodeFromSap {}", sapSiteCodeFromSap.size());

        final List<Location> locationIdWithSapSiteCode = locationRepository.findLocationByLastUpdatedSourceBetween(startTime, endTime);
        logger.debug("locationIdWithSapSiteCode {}", locationIdWithSapSiteCode.size());

        for (String sapSiteCode : sapSiteCodeFromSap) {
            logger.debug("sapSiteCode one by one .. {}", sapSiteCode);
        }
        for (Location locationSapId : locationIdWithSapSiteCode) {
            logger.debug("locationIdWithSapSiteCode by one .. {}", locationSapId.getLocationId());
        }


        List<String> additionalSapSiteCountInSap = new ArrayList<>();
        List<String> additionalSapSiteCountInMongo = new ArrayList<>();


        if (!locationIdWithSapSiteCode.isEmpty()) {
            final List<String> sapSiteCodeFromMongo = locationIdWithSapSiteCode.stream().filter(item -> item.getSapSiteCode() != null).map(item -> item.getSapSiteCode()).distinct().collect(Collectors.toList());
            logger.debug("sapSiteCodeFromMongo {}", sapSiteCodeFromMongo.size());

            dataIntegrityResult.setSapSiteCountInSap(sapSiteCodeFromSap.size());
            dataIntegrityResult.setSapSiteCountInMongo(sapSiteCodeFromMongo.size());

            if (!sapSiteCodeFromSap.isEmpty() && !sapSiteCodeFromMongo.isEmpty()) {
                logger.debug("Setting additional sapsite counts");
                additionalSapSiteCountInSap = (List<String>) CollectionUtils.subtract(sapSiteCodeFromSap, sapSiteCodeFromMongo);
                additionalSapSiteCountInMongo = (List<String>) CollectionUtils.subtract(sapSiteCodeFromMongo, sapSiteCodeFromSap);
            }

        }

        if ((applicationConfig.isShouldEnableEventStreamRecon())) {
            long windowStart = startTime.toEpochMilli();
            long windowEnd = endTime.toEpochMilli();
            List<String> streamData = locationEventKsqlRepo.getLocationFullDocEvents(windowStart, windowEnd);
            logger.debug("streamData:: {}", streamData);
            List<String> missingLocationEvents = new ArrayList<>();
            List<FilteredLocationEvent> filteredLocationeventsList = new ArrayList<>();
            filteredLocationeventsList = filteredLocationEventRepository.findLocationByLastUpdatedBetween(startTime, endTime);
            logger.debug("filteredLocationEvents {}", filteredLocationeventsList);
            missingLocationEvents = retrieveMissingLocationEventsInEs(sapSiteCodeFromSap, streamData, filteredLocationeventsList);
            logger.debug("missingLocationEvents {}", missingLocationEvents);
            dataIntegrityResult.setMissingLocationEvents(missingLocationEvents);

        }
        logger.debug("additionalSapSiteCountInSap {}", additionalSapSiteCountInSap);
        logger.debug("additionalSapSiteCountInMongo {}", additionalSapSiteCountInMongo);
        dataIntegrityResult.setAdditionalSapSiteCountInSap(additionalSapSiteCountInSap);
        dataIntegrityResult.setAdditionalSapSiteCountInMongo(additionalSapSiteCountInMongo);

    }

    private List<String> retrieveMissingLocationEventsInEs(List<String> sapSiteCodeFromSap, List<String> streamData, List<FilteredLocationEvent> filteredLocationeventsList) {
        List<String> missingLocationEventsInEs = new ArrayList<>();
        sapSiteCodeFromSap.removeAll(streamData);
        sapSiteCodeFromSap.removeAll(filteredLocationeventsList.stream().map(sapsite -> sapsite.getSapSiteCode()).distinct().collect(Collectors.toList()));
        missingLocationEventsInEs = sapSiteCodeFromSap;
        logger.debug("Missing Location Event Ids : {}", missingLocationEventsInEs);
        return missingLocationEventsInEs;
    }

    private List<String> retrieveMissingLocationTimesEventsInEs(List<String> locationIdFromSap, List<String> streamData, List<FilteredLocationEvent> filteredLocationeventsList) {
        List<String> missingLocationEventsInEs = new ArrayList<>();
        locationIdFromSap.removeAll(streamData);
        //Only one filtering condition is present in extractor times. Same scenario  was already considered for
        //filtered event collection for location ,so same filtered collection can be used here and pick only the documents
        //which has matching filteringReason.
        List<String> filteredLocationTimesEventMatchingReason = filteredLocationeventsList.stream().filter(filteredLocationEvent -> filteredLocationEvent.getFilteredReason().equals(SAP_SITE_INVALID_GLN)).map(FilteredLocationEvent::getSapSiteCode).distinct().collect(Collectors.toList());
        for (String sapId : filteredLocationTimesEventMatchingReason) {
            try {
                locationIdFromSap = locationIdFromSap.stream().filter(locationId -> !locationId.substring(locationId.length() - 5, locationId.length() - 1).equals(sapId)).collect(Collectors.toList());
            } catch (Exception e) {
                logger.error("Error on filtering stream in times recon {}", e.getMessage());
            }
        }
        missingLocationEventsInEs = locationIdFromSap;
        logger.debug("Missing Location Times Event Ids : {}", missingLocationEventsInEs);
        return missingLocationEventsInEs;
    }

}



