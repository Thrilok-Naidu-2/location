package com.marksandspencer.extractor.domain.kafka;

import com.marksandspencer.extractor.domain.persistence.LocationEnums.CHType;
import com.marksandspencer.extractor.domain.persistence.LocationEnums.FoodType;
import com.marksandspencer.extractor.domain.persistence.LocationEnums.LocationType;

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

    public static final String[] LOCATION_ID = {"0001", "0003", "0005", "0006", "0007", "0008", "0009", "0010", "0011", "0012", "0013", "0014", "0015", "0016", "0017", "0020"};

    public static final String PARTNERFUNCCODE = "ZO";

    public static final String NOT_DEFINED = "NotDefined";

    public static final Map<String, CHType> locationTypeIdCHTypeMap;

    public static final Map<String, FoodType> storeTypeCodeFoodTypeMap;

    public static final Map<String, LocationType> locationTypeNameMap;

    static {
        final Map<String, String> blockingMap = new HashMap<String, String>();
        blockingMap.put("01", "CreationInProgress");
        blockingMap.put("02", "OpenForDelivery");
        blockingMap.put("03", "StockManagementApplicationLive");
        blockingMap.put("04", "TemporaryClosure");
        blockingMap.put("05", "SiteClosing");
        blockingMap.put(NOT_DEFINED, NOT_DEFINED);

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

        final Map<String, LocationType> locationTypeMap = new HashMap<>();
        locationTypeMap.put("01", LocationType.AMBIENT_ONLY_DC);
        locationTypeMap.put("02", LocationType.BP_STORE);
        locationTypeMap.put("03", LocationType.CAFE);
        locationTypeMap.put("04", LocationType.CATERING_FACILITY);
        locationTypeMap.put("05", LocationType.CHILLED_AND_AMBIENT);
        locationTypeMap.put("06", LocationType.COMPUTER_CENTRE);
        locationTypeMap.put("07", LocationType.CONSOLIDATION_DC);
        locationTypeMap.put("08", LocationType.CONSOLIDATION_STORE);
        locationTypeMap.put("09", LocationType.E_COMM);
        locationTypeMap.put("10", LocationType.FOOD_OUTLET);
        locationTypeMap.put("11", LocationType.FOOD_SAMPLE);
        locationTypeMap.put("12", LocationType.FRN_COUNTRY);
        locationTypeMap.put("13", LocationType.FRN_LINE);
        locationTypeMap.put("14", LocationType.FRN_FOOD);
        locationTypeMap.put("15", LocationType.FROZEN_DC);
        locationTypeMap.put("16", LocationType.FULL_LINE);
        locationTypeMap.put("17", LocationType.HEAD_OFFICE);
        locationTypeMap.put("18", LocationType.HOME_STORE);
        locationTypeMap.put("19", LocationType.HONG_KONG_STORE);
        locationTypeMap.put("20", LocationType.INTERNAL_DC);
        locationTypeMap.put("21", LocationType.IRELAND_FULL_LINE);
        locationTypeMap.put("22", LocationType.IRELAND_SIMPLY_FD);
        locationTypeMap.put("23", LocationType.MOTO);
        locationTypeMap.put("24", LocationType.NDC);
        locationTypeMap.put("25", LocationType.OUTLET_PART);
        locationTypeMap.put("26", LocationType.OUTLET_STORE);
        locationTypeMap.put("27", LocationType.SATELLITE);
        locationTypeMap.put("28", LocationType.SIMPLY_FOOD);
        locationTypeMap.put("29", LocationType.SSP_AIR);
        locationTypeMap.put("30", LocationType.SSP_RAIL);
        locationTypeMap.put("31", LocationType.WAREHOUSE);
        locationTypeMap.put("32", LocationType.IT_OPERATIONS);
        locationTypeMap.put("33", LocationType.STORE_TEST_RIG);
        locationTypeMap.put("34", LocationType.MAIL_ORDER);
        locationTypeMap.put("35", LocationType.REGIONAL_CENTRE);
        locationTypeMap.put("36", LocationType.GM_SAMPLE);
        locationTypeMap.put("37", LocationType.TEMP_NO);
        locationTypeMap.put("38", LocationType.EVENT);
        locationTypeMap.put("39", LocationType.CLOSED);
        locationTypeMap.put("40", LocationType.SSP_HOSPITALS);
        locationTypeMap.put("41", LocationType.CHINA_STORE);
        locationTypeMap.put("42", LocationType.INDIA_STORE);
        locationTypeMap.put("43", LocationType.INTL_FRANCH);
        locationTypeMap.put("44", LocationType.OVERSEAS_DC);
        locationTypeMap.put("45", LocationType.REPROCESSOR);
        locationTypeMap.put("46", LocationType.DELI);
        locationTypeMap.put("47", LocationType.IN_STORE_CAFE);
        locationTypeMap.put("48", LocationType.RESTAURANT);
        locationTypeMap.put("49", LocationType.KITCHEN);
        locationTypeMap.put("50", LocationType.HOT_FOOD_MOVE);
        locationTypeMap.put("51", LocationType.HOT_FOOD_POD);
        locationTypeMap.put("52", LocationType.FRANCE);
        locationTypeMap.put("53", LocationType.PER_UNA_DC);
        locationTypeMap.put("54", LocationType.OUTLETS_ONLY_DC);
        locationTypeMap.put("55", LocationType.INTERNATIONAL_STORE);
        locationTypeMap.put("56", LocationType.NL_FULL_LINE);
        locationTypeMap.put("57", LocationType.WH_SMITH);
        locationTypeMap.put("58", LocationType.COMPASS_UK);
        locationTypeMap.put("59", LocationType.RELAY_FRANCE);
        locationTypeMap.put("60", LocationType.NS_STATIONS);
        locationTypeMap.put("61", LocationType.GIFT_CARD_PARTNER);
        locationTypeMap.put("62", LocationType.BP_NETHERLANDS);
        locationTypeMap.put("63", LocationType.FSV_LOCATIONS);
        locationTypeMap.put("65", LocationType.SFH_INVEST);
        locationTypeMap.put("67", LocationType.MNS_BELGIUM);
        locationTypeMap.put("68", LocationType.TOURVEST_INFLIGHT);
        locationTypeMap.put("69", LocationType.WHS_HIGH_STREET);
        locationTypeMap.put("70", LocationType.WHS_TRAVEL_STORES);
        locationTypeMap.put("71", LocationType.WHS_TRAVEL_STORES);
        locationTypeMap.put("99", LocationType.POS_RETAIL_REF);
        locationTypeMap.put(NOT_DEFINED, LocationType.NOT_DEFINED);

        locationTypeNameMap = Collections.unmodifiableMap(locationTypeMap);


    }

    SiteConstants() {
    }
}
