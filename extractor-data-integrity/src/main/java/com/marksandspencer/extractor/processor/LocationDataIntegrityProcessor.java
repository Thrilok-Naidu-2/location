package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.projection.LocationIdWithSapSiteCode;
import com.marksandspencer.extractor.repository.LocationRepository;
import com.marksandspencer.helper.location.DataReconciliationHelper;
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

    public LocationDataIntegrityProcessor(final LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * For Location Interface, location id and sap site code will be fetched from Mongo and compared with I0882 data.
     */
    @Override
    public DataIntegrityResult getDataIntegrityResult(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();

        final List<LocationIdWithSapSiteCode> fullLocationList = locationRepository.findLocationByLastUpdatedSourceBetween(startTime, endTime);
        logger.info("Count of location updated for date range {}", fullLocationList.size());

        reconcileLocationId(mdInterface, startTime, endTime, dataIntegrityResult);
        reconcileSapSiteCode(mdInterface, startTime, endTime, dataIntegrityResult);

        return dataIntegrityResult;

    }

    /**
     * Below method compare Location Id of SAP and DB and store the delta in Reconciliation DB.
     */
    private void reconcileLocationId(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {

        List<String> locationIdPresentInSapNotInMongo = new ArrayList<>();
        List<String> locationIdPresentInMongoNotInSap = new ArrayList<>();

        final List<String> locationIdFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getLocationCode()).distinct().collect(Collectors.toList());
        final List<LocationIdWithSapSiteCode> locationIdWithSapSiteCode = locationRepository.findLocationByLastUpdatedSourceBetween(startTime, endTime);
        final List<String> locationIdFromMongo = locationIdWithSapSiteCode.stream().map(item -> item.getLocationId()).distinct().collect(Collectors.toList());

        locationIdFromSap.sort(null);
        locationIdFromMongo.sort(null);

        DataReconciliationHelper.compareSortedLists(locationIdFromSap, locationIdFromMongo, locationIdPresentInSapNotInMongo, locationIdPresentInMongoNotInSap);

        dataIntegrityResult.setLocationCountInSap(locationIdFromSap.size());
        dataIntegrityResult.setLocationCountInMongo(locationIdFromMongo.size());
        dataIntegrityResult.setAdditionalLocationsInSap(locationIdPresentInSapNotInMongo);
        dataIntegrityResult.setAdditionalLocationsInMongo(locationIdPresentInMongoNotInSap);

    }

    /**
     * Below method compare Sap Site Code of SAP and DB and store the delta in Reconciliation DB.
     */
    private void reconcileSapSiteCode(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {

        List<String> sapSiteCodePresentInSapNotInMongo = new ArrayList<>();
        List<String> sapSiteCodePresentInMongoNotInSap = new ArrayList<>();

        final List<String> sapSiteCodeFromSap = mdInterface.getMdInterfaceItems().stream().map(item -> item.getSite()).distinct().collect(Collectors.toList());
        final List<LocationIdWithSapSiteCode> locationIdWithSapSiteCode = locationRepository.findLocationByLastUpdatedSourceBetween(startTime, endTime);
        final List<String> sapSiteCodeFromMongo = locationIdWithSapSiteCode.stream().filter(item -> item.getSapSiteCode() != null).map(item -> item.getSapSiteCode()).distinct().collect(Collectors.toList());

        sapSiteCodeFromSap.sort(null);
        sapSiteCodeFromMongo.sort(null);

        DataReconciliationHelper.compareSortedLists(sapSiteCodeFromSap, sapSiteCodeFromMongo, sapSiteCodePresentInSapNotInMongo, sapSiteCodePresentInMongoNotInSap);

        dataIntegrityResult.setSapSiteCountInSap(sapSiteCodeFromSap.size());
        dataIntegrityResult.setSapSiteCountInMongo(sapSiteCodeFromMongo.size());
        dataIntegrityResult.setAdditionalSapSiteCountInSap(sapSiteCodePresentInSapNotInMongo);
        dataIntegrityResult.setAdditionalSapSiteCountInMongo(sapSiteCodePresentInMongoNotInSap);

    }

}



