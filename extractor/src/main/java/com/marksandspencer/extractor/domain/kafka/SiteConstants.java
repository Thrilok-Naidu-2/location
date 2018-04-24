package com.marksandspencer.extractor.domain.kafka;

import com.marksandspencer.extractor.domain.persistence.LocationEnums.CHType;
import com.marksandspencer.extractor.domain.persistence.LocationEnums.FoodType;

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

    public static final Map<String, CHType> locationTypeIdCHTypeMap;

    public static final Map<String, FoodType> storeTypeCodeFoodTypeMap;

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

        final Map<String, CHType> cHTypeMap = new HashMap<>();
        cHTypeMap.put("0001", CHType.THIRD_PARTY_DC);
        cHTypeMap.put("0002", CHType.FSV_SUPPLIER);
        cHTypeMap.put("0003", CHType.CON_STORE);
        cHTypeMap.put("0004", CHType.DIRECT_SUPPLIER);
        cHTypeMap.put("0005", CHType.ECOMM_STORE);
        cHTypeMap.put("0006", CHType.ECOM_DC);
        cHTypeMap.put("0007", CHType.HOLDING_CENTRE);
        cHTypeMap.put("0008", CHType.INTERNATIONAL_CM_STORE);
        cHTypeMap.put("0009", CHType.INTERNATIONAL_DC);
        cHTypeMap.put("0010", CHType.INTERNATIONAL_WHOLESALE_STORE);
        cHTypeMap.put("0011", CHType.NATIONAL_DC);
        cHTypeMap.put("0012", CHType.OUTLET_DC);
        cHTypeMap.put("0013", CHType.OUTLET_STORE);
        cHTypeMap.put("0014", CHType.REGIONAL_DC);
        cHTypeMap.put("0015", CHType.MAINCHAIN_STORE);
        cHTypeMap.put("0016", CHType.INTERNATIONAL_WHOLESALE_ACCOUNT);
        cHTypeMap.put("0017", CHType.INTERNATIONAL_CROSSDOCK);
        cHTypeMap.put("0018", CHType.PORT);
        cHTypeMap.put("0019", CHType.FOODS_SITE);
        cHTypeMap.put("0020", CHType.INTERNATIONAL_HUB);

        locationTypeIdCHTypeMap = Collections.unmodifiableMap(cHTypeMap);

        final Map<String, FoodType> foodTypeMap = new HashMap<>();
        foodTypeMap.put("R", FoodType.TRADING_STORE);
        foodTypeMap.put("B", FoodType.CHILLED_AND_AMBIENT_DC);
        foodTypeMap.put("C", FoodType.NON_TRADING_STORE);
        foodTypeMap.put("S", FoodType.FROZEN_DC);
        foodTypeMap.put("T", FoodType.LONG_LIFE_DC);
        foodTypeMap.put("I", FoodType.EXPORT_DC);

        storeTypeCodeFoodTypeMap = Collections.unmodifiableMap(foodTypeMap);

    }
}
