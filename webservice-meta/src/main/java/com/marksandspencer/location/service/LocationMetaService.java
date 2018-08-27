package com.marksandspencer.location.service;

import com.marksandspencer.location.domain.DataIntegrityResult;
import com.marksandspencer.location.domain.projections.AdditionalDataMongo;
import com.marksandspencer.location.domain.projections.AdditionalDataSap;


public interface LocationMetaService {


	/**
	 * This method will return LocationIntegrityData by searching with criteria.
	 * @param fromdate accepts date in dd.mm.yyyy HH:mm:ss , throws ParseException
	 * @param todate accepts date in dd.mm.yyyy HH:mm:ss, throws ParseException
	 * */
	DataIntegrityResult getLocationIntegrityDataForDateRange(String fromdate, String todate);

    AdditionalDataSap getAdditionalDataInSap(String fromdate, String todate);

	AdditionalDataMongo getAdditionalDataInMongo(String fromdate, String todate);


}
