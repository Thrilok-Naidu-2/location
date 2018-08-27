package com.marksandspencer.location.factory;

import com.marksandspencer.location.domain.DataIntegrityResult;
import com.marksandspencer.location.domain.projections.AdditionalDataMongo;
import com.marksandspencer.location.domain.projections.AdditionalDataSap;
import com.marksandspencer.location.helper.DataReconciliationHelper;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;


public class LocationMetaFactory {

	private static final String DEFAULT_ID = "DEBMAS06_0000001261205613";

	public static final String DATETIME_PATTERN = "dd.MM.yyyy HH:mm:ss";


	/**
	 * Default Location.
	 *
	 * @return default mock location object
	 */
	public static DataIntegrityResult getDataIntegrityResult() {
		return getDataIntegrityResult(DEFAULT_ID);
	}

	/**
	 * The fields of Location with mock data added in.
	 *
	 * @return mocked location object
	 */

	private static DataIntegrityResult getDataIntegrityResult(final String locationId) {
		final DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
		return dataIntegrityResult;
	}

	private static Instant getFormattedTimestamp() {
		return Instant.now();
	}


	public static DataIntegrityResult getLocationIntegrityData() {

		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
		final String startTimeValue = "09.07.2018 06:16:37";
		final String endTimeValue = "09.07.2018 06:20:56";
        final String lastUpdatedSourceValue = "13.08.2018 06:00:32";

		Instant startTime = DataReconciliationHelper.getInstantForDateTime(startTimeValue, DATETIME_PATTERN);
		Instant endTime = DataReconciliationHelper.getInstantForDateTime(endTimeValue, DATETIME_PATTERN);
		Instant lastUpdatedSource = DataReconciliationHelper.getInstantForDateTime(lastUpdatedSourceValue, DATETIME_PATTERN);

        dataIntegrityResult.setStartTime(startTime);
		dataIntegrityResult.setEndTime(endTime);
		dataIntegrityResult.setLocationCountInMongo(0);
		dataIntegrityResult.setLocationCountInSap(1);
		dataIntegrityResult.setSapSiteCountInMongo(0);
		dataIntegrityResult.setSapSiteCountInSap(1);
		List<String> additionalLocationInMongo = new ArrayList<>();
		additionalLocationInMongo.add("5012068020109");
		dataIntegrityResult.setAdditionalLocationsInMongo(additionalLocationInMongo);
		List<String> additionalLocationInSap = new ArrayList<>();
		additionalLocationInSap.add("5012068007704");
		dataIntegrityResult.setAdditionalLocationsInSap(additionalLocationInSap);
		List<String> additionalSapSitesInMongo = new ArrayList<>();
		additionalSapSitesInMongo.add("6101");
		dataIntegrityResult.setAdditionalSapSiteCountInMongo(additionalSapSitesInMongo);
		List<String> additionalSapSiteInSap = new ArrayList<>();
		additionalSapSiteInSap.add("0770");
        dataIntegrityResult.setAdditionalSapSiteCountInSap(additionalSapSiteInSap);
        dataIntegrityResult.setLastUpdatedSource(lastUpdatedSource);
		return dataIntegrityResult;

	}


    public static AdditionalDataSap getAdditionalDataInSap() {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        List<String> additionalLocationInSap = new ArrayList<>();
        additionalLocationInSap.add("5012068007704");
        dataIntegrityResult.setAdditionalLocationsInSap(additionalLocationInSap);

        List<String> additionalSapSiteInSap = new ArrayList<>();
        additionalSapSiteInSap.add("0770");
        dataIntegrityResult.setAdditionalSapSiteCountInSap(additionalSapSiteInSap);

        return new AdditionalDataSap(dataIntegrityResult.getAdditionalLocationsInSap(), dataIntegrityResult.getAdditionalSapSiteCountInSap());
    }

	public static AdditionalDataMongo getAdditionalDataInMongo() {

		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        List<String> additionalSapSitesInMongo = new ArrayList<>();
        additionalSapSitesInMongo.add("6101");
		dataIntegrityResult.setAdditionalSapSiteCountInMongo(additionalSapSitesInMongo);

        List<String> additionalLocationInMongo = new ArrayList<>();
        additionalLocationInMongo.add("5012068020109");
		dataIntegrityResult.setAdditionalLocationsInMongo(additionalLocationInMongo);

		return new AdditionalDataMongo(dataIntegrityResult.getAdditionalLocationsInMongo(), dataIntegrityResult.getAdditionalSapSiteCountInMongo());
	}

}
