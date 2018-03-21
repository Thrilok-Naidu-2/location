package com.marksandspencer.extractor.domain.kafka;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by c2072347 on 27/04/2017.
 */
public class SiteConstants {
    public static final Map<String, String> blockingReasonMap;

    public static final Map<String, String> siteCatMap;

    public static final String ROLE_Z2 = "Z2";

    public static final String DEP_ZSIT = "ZSIT";

    public static final String[] LOCATION_ID = { "0001", "0003", "0005", "0006", "0007", "0008", "0009", "0010", "0011", "0012", "0013", "0014", "0015", "0016", "0017", "0020"};

    public static final String PARTNERFUNCCODE = "ZO";

    static {
        final Map<String, String> blockingMap = new HashMap<String, String>();
        blockingMap.put("01", "CreationInProgress");
        blockingMap.put("02", "OpenForDelivery");
        blockingMap.put("03", "StockManagementApplicationLive");
        blockingMap.put("04", "TemporaryClosure");
        blockingMap.put("05", "SiteClosing");
        blockingMap.put("NotDefined", "NotDefined");

        blockingReasonMap = Collections.unmodifiableMap(blockingMap);

        final Map<String, String> categoryMap = new HashMap<String, String>();
        categoryMap.put("A", "Store");
        categoryMap.put("B", "Warehouse");
        siteCatMap = Collections.unmodifiableMap(categoryMap);


    }
}
