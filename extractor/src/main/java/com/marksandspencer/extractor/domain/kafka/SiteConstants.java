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
