package com.marksandspencer.extractor.factory;


import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.helper.location.DataReconciliationHelper;

import java.util.ArrayList;
import java.util.List;

public class DataIntegrityResultFactory {

    DataIntegrityResultFactory() {
    }

    public static final String CLSMAS03 = "CLSMAS03";

    public static List<DataIntegrityResult> createDataIntegrityResultsList() {

        List<DataIntegrityResult> dataIntegrityResults = new ArrayList<DataIntegrityResult>();
        dataIntegrityResults.add(createDataIntegrityResult(CLSMAS03, "0000001261238875"));
        dataIntegrityResults.add(createDataIntegrityResult(CLSMAS03, "0000001261238876"));
        dataIntegrityResults.add(createDataIntegrityResult(CLSMAS03, "0000001261238878"));
        return dataIntegrityResults;

    }

    private static DataIntegrityResult createDataIntegrityResult(String idocType, String idocNum) {

        DataIntegrityResult dataIntegrityResult = new DataIntegrityResult();
        dataIntegrityResult.setStartTime(DataReconciliationHelper.getInstantForDateTime("08.08.2018 00:00:00", "dd.MM.yyyy HH:mm:ss"));
        dataIntegrityResult.setEndTime(DataReconciliationHelper.getInstantForDateTime("08.08.2018 01:00:00", "dd.MM.yyyy HH:mm:ss"));
        dataIntegrityResult.setSourceTransactionId(idocType + "_" + idocNum);
        return dataIntegrityResult;

    }

}
