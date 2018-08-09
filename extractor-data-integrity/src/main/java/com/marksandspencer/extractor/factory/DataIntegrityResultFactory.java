package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.enums.InterfaceType;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.helper.location.DataReconciliationHelper;

import java.util.ArrayList;
import java.util.List;

public class DataIntegrityResultFactory {

	public static List<DataIntegrityResult> createDataIntegrityResultsListForI0005() {

		List<DataIntegrityResult> dataIntegrityResults = new ArrayList<DataIntegrityResult>();
		dataIntegrityResults.add(createDataIntegrityResultForInterface(InterfaceType.I0005, "DEBMAS06", "0000001261238875"));
		dataIntegrityResults.add(createDataIntegrityResultForInterface(InterfaceType.I0005, "DEBMAS06", "0000001261238876"));
		dataIntegrityResults.add(createDataIntegrityResultForInterface(InterfaceType.I0005, "DEBMAS06", "0000001261238878"));
		return dataIntegrityResults;

	}

	private static DataIntegrityResult createDataIntegrityResultForInterface(InterfaceType interfaceType, String iDocType, String idocNum) {

		DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
		dataIntegrityResult.setInterfaceType(interfaceType);
		dataIntegrityResult.setStartTime(DataReconciliationHelper.getInstantForDateTime("08.08.2018 00:00:00", "dd.MM.yyyy HH:mm:ss"));
		dataIntegrityResult.setEndTime(DataReconciliationHelper.getInstantForDateTime("08.08.2018 01:00:00", "dd.MM.yyyy HH:mm:ss"));
		dataIntegrityResult.setSourceTransactionId(iDocType + "_" + idocNum);
		return dataIntegrityResult;

	}

}
