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
        blockingMap.put("01", "Creation in Progress");
        blockingMap.put("02", "Open for Delivery");
        blockingMap.put("03", "Stock Management Applications Live");
        blockingMap.put("04", "Temporary Closure");
        blockingMap.put("05", "Site Closing");
        blockingReasonMap = Collections.unmodifiableMap(blockingMap);

        final Map<String, String> categoryMap = new HashMap<String, String>();
        categoryMap.put("A", "Store");
        categoryMap.put("B", "Warehouse");
        siteCatMap = Collections.unmodifiableMap(categoryMap);
    }
}
