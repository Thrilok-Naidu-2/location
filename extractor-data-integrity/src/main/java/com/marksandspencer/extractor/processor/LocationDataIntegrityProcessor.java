package com.marksandspencer.extractor.processor;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.domain.persistence.FilteredLocationEvent;
import com.marksandspencer.extractor.domain.persistence.Location;
import com.marksandspencer.extractor.kafka.ksql.LocationFullDocEventPullQuery;
import com.marksandspencer.extractor.repository.FilteredLocationEventRepository;
import com.marksandspencer.extractor.repository.LocationRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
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

	@Value("${location.dataintegrity.shouldEnableEventStreamRecon:}")
	private boolean shouldEnableEventStreamRecon;

	public void setShouldEnableEventStreamRecon(boolean shouldEnableEventStreamRecon) {
		this.shouldEnableEventStreamRecon = shouldEnableEventStreamRecon;
	}

	@Autowired
	LocationFullDocEventPullQuery locationFullDocEventPullQuery;

	@Autowired
	FilteredLocationEventRepository filteredLocationEventRepository;

	public LocationDataIntegrityProcessor(LocationRepository locationRepository, LocationFullDocEventPullQuery locationFullDocEventPullQuery, FilteredLocationEventRepository filteredLocationEventRepository) {
		this.locationRepository = locationRepository;
		this.locationFullDocEventPullQuery = locationFullDocEventPullQuery;
		this.filteredLocationEventRepository = filteredLocationEventRepository;
	}

//	public LocationDataIntegrityProcessor(final LocationRepository locationRepository) {
//		this.locationRepository = locationRepository;
//	}

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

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

		final List<String> locationIdFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getLocationCode() != null ).map(item -> item.getLocationCode()).distinct().collect(Collectors.toList());
		logger.debug("locationIdFromSap.. " + locationIdFromSap.size());
		final List<Location> locationIdWithSapSiteCode = locationRepository.findLocationByLastUpdatedSourceBetween(startTime, endTime);
		logger.debug("locationIdWithSapSiteCode.. " + locationIdWithSapSiteCode.size());

		List<String> additionalLocationsInSap = new ArrayList<>();
		List<String> additionalLocationsInMongo = new ArrayList<>();

		for (String locationId : locationIdFromSap) {
			logger.debug("locationIdFromSap one by one .. " + locationId);
		}
		for (Location locationSapId : locationIdWithSapSiteCode) {
			logger.debug("locationIdWithSapSiteCode one by one .. " + locationSapId.getLocationId());
		}

//		if (!locationIdFromSap.isEmpty()) {
//			locationIdFromSap.removeAll(null);
//		}
//		if (!locationIdWithSapSiteCode.isEmpty()) {
//			locationIdWithSapSiteCode.removeAll(null);
//		}
		for (String locationId : locationIdFromSap) {
			logger.debug("locationIdFromSap one by one .. " + locationId);
		}
		for (Location locationSapId : locationIdWithSapSiteCode) {
			logger.debug("locationIdWithSapSiteCode one by one .. " + locationSapId.getLocationId());
		}
		if (!locationIdWithSapSiteCode.isEmpty()) {
			final List<String> locationIdFromMongo = locationIdWithSapSiteCode.stream().map(item -> item.getLocationId()).distinct().collect(Collectors.toList());
			logger.debug("locationIdFromMongo.. " + locationIdFromMongo.size());
			dataIntegrityResult.setLocationCountInSap(locationIdFromSap.size());
			dataIntegrityResult.setLocationCountInMongo(locationIdFromMongo.size());
			if (!locationIdFromMongo.isEmpty() && !locationIdFromSap.isEmpty()) {
				logger.debug("Setting location additional counts");
				additionalLocationsInSap = (List<String>) CollectionUtils.subtract(locationIdFromSap, locationIdFromMongo);
				additionalLocationsInMongo = (List<String>) CollectionUtils.subtract(locationIdFromMongo, locationIdFromSap);

			}
		}
		logger.debug("additionalLocationsInSap"  + additionalLocationsInSap);
		logger.debug("additionalLocationsInMongo"  + additionalLocationsInMongo);
		dataIntegrityResult.setAdditionalLocationsInSap(additionalLocationsInSap);
		dataIntegrityResult.setAdditionalLocationsInMongo(additionalLocationsInMongo);
	}

	/**
	 * Below method compare Sap Site Code of SAP and DB and store the delta in Reconciliation DB.
	 */
	private void reconcileSapSiteCode(final I0882Message.MdInterface mdInterface, final Instant startTime, final Instant endTime, final DataIntegrityResult dataIntegrityResult) {

		final List<String> sapSiteCodeFromSap = mdInterface.getMdInterfaceItems().stream().filter(item -> item.getSite() != null).map(item -> item.getSite()).distinct().collect(Collectors.toList());
		logger.debug("sapSiteCodeFromSap " + sapSiteCodeFromSap.size());

		final List<Location> locationIdWithSapSiteCode = locationRepository.findLocationByLastUpdatedSourceBetween(startTime, endTime);
		logger.debug("locationIdWithSapSiteCode " + locationIdWithSapSiteCode.size());


//		if (!sapSiteCodeFromSap.isEmpty()) {
//			sapSiteCodeFromSap.removeAll(null);
//		}
//		if (!locationIdWithSapSiteCode.isEmpty()) {
//			locationIdWithSapSiteCode.removeAll(null);
//		}

		for (String sapSiteCode : sapSiteCodeFromSap) {
			logger.debug("sapSiteCode one by one .. " + sapSiteCode);
		}
		for (Location locationSapId : locationIdWithSapSiteCode) {
			logger.debug("locationIdWithSapSiteCode by one .. " + locationSapId.getLocationId());
		}



		List<String> additionalSapSiteCountInSap = new ArrayList<>();
		List<String> additionalSapSiteCountInMongo = new ArrayList<>();
		List<String> missingLocationEvents = new ArrayList<>();
		List<FilteredLocationEvent> filteredLocationeventsList = new ArrayList<>();

		if (!locationIdWithSapSiteCode.isEmpty()) {
			final List<String> sapSiteCodeFromMongo = locationIdWithSapSiteCode.stream().filter(item -> item.getSapSiteCode() != null).map(item -> item.getSapSiteCode()).distinct().collect(Collectors.toList());
			logger.debug("sapSiteCodeFromMongo " + sapSiteCodeFromMongo.size());

			dataIntegrityResult.setSapSiteCountInSap(sapSiteCodeFromSap.size());
			dataIntegrityResult.setSapSiteCountInMongo(sapSiteCodeFromMongo.size());

			if (!sapSiteCodeFromSap.isEmpty() && !sapSiteCodeFromMongo.isEmpty()) {
				logger.debug("Setting additional sapsite counts");
				additionalSapSiteCountInSap = (List<String>) CollectionUtils.subtract(sapSiteCodeFromSap, sapSiteCodeFromMongo);
				additionalSapSiteCountInMongo = (List<String>) CollectionUtils.subtract(sapSiteCodeFromMongo, sapSiteCodeFromSap);
			}

		}

		if (shouldEnableEventStreamRecon) {
			long windowStart = startTime.toEpochMilli();
			long windowEnd = endTime.toEpochMilli();
			List<String> streamData = locationFullDocEventPullQuery.getLocationFullDocEvents(windowStart, windowEnd);
			logger.info("streamData::"  + streamData);
			filteredLocationeventsList = filteredLocationEventRepository.findLocationByLastUpdatedBetween(startTime, endTime);
			logger.info("filteredLocationEvents"  + filteredLocationeventsList);
			missingLocationEvents = retrieveMissingLocationEventsInEs(sapSiteCodeFromSap, streamData, filteredLocationeventsList);
			logger.info("missingLocationEvents"  + missingLocationEvents);
			dataIntegrityResult.setMissingLocationEvents(missingLocationEvents);

		}
		logger.debug("additionalSapSiteCountInSap"  + additionalSapSiteCountInSap);
		logger.debug("additionalSapSiteCountInMongo"  + additionalSapSiteCountInMongo);
		dataIntegrityResult.setAdditionalSapSiteCountInSap(additionalSapSiteCountInSap);
		dataIntegrityResult.setAdditionalSapSiteCountInMongo(additionalSapSiteCountInMongo);

	}

	private List<String> retrieveMissingLocationEventsInEs(List<String> sapSiteCodeFromSap, List<String> streamData, List<FilteredLocationEvent> filteredLocationeventsList) {
		List<String> missingLocationEventsInEs = new ArrayList<>();
		sapSiteCodeFromSap.removeAll(streamData);
		sapSiteCodeFromSap.removeAll(filteredLocationeventsList.stream().map(sapsite -> sapsite.getSapSiteCode()).distinct().collect(Collectors.toList()));
		missingLocationEventsInEs = sapSiteCodeFromSap;
		logger.debug("Missing Location Event Ids : " + missingLocationEventsInEs);
		return missingLocationEventsInEs;
	}

}



