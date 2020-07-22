package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class LocationEnums {

    public static final String NOT_DEFINED = LoggingConstants.STRING_NOT_DEFINED;

    public enum LocationCategory {

        STORE("Store"),
        DISTRIBUTION_CENTER("DistributionCenter"),
        NOT_DEFINED(LocationEnums.NOT_DEFINED);

        private final String value;

        private static final Map<String, LocationCategory> CONSTANTS = new HashMap<String, LocationCategory>();

        static {
            for (LocationEnums.LocationCategory c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        private LocationCategory(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }

        public static LocationEnums.LocationCategory fromValue(final String value) {
            final LocationEnums.LocationCategory constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

    }

    public enum LocationProfile {

        M_S_STORES("MSStores"),
        M_S_DISTRIBUTION_CENTRES("MSDistributionCentres"),
        PARTNER_STORES("PartnerStores"),
        DUMMY_STORES_M_S("DummyStoresMS"),
        DO_NOT_USE("DoNotUse"),
        PARTNER_DC("PartnerDC"),
        FSV_LOCATIONS("FSVLocations"),
        NOT_DEFINED(LocationEnums.NOT_DEFINED);

        private static final Map<String, LocationProfile> CONSTANTS = new HashMap<String, LocationProfile>();

        private final String value;


        static {
            for (LocationEnums.LocationProfile c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        private LocationProfile(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }

        public static LocationEnums.LocationProfile fromValue(final String value) {
            final LocationEnums.LocationProfile constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }

    }

    public enum ContactLocationType {
        OFFICE_PHONE_1("Office1"),
        OFFICE_PHONE_2("Office2"),
        REGIONAL_OFFICE("RegionalOffice"),
        HEAD_OFFICE("HeadOffice"),
        NOT_DEFINED(LocationEnums.NOT_DEFINED);

        private static final Map<String, ContactLocationType> CONSTANTS = new HashMap<String, ContactLocationType>();

        private final String value;

        static {
            for (ContactLocationType c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        private ContactLocationType(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }

        public static ContactLocationType fromValue(final String value) {
            final ContactLocationType constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }
    }

    public enum LegacyValues {
        LEGACY_DEPT_NO("ZSIT"),
        LEGACY_ROLE("Z2"),
        NOT_DEFINED(LocationEnums.NOT_DEFINED);

        private static final Map<String, LegacyValues> CONSTANTS = new HashMap<String, LegacyValues>();

        private final String value;

        static {
            for (LocationEnums.LegacyValues c : values()) {
                CONSTANTS.put(c.value, c);
            }
        }

        private LegacyValues(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }

        public static LocationEnums.LegacyValues fromValue(final String value) {
            final LocationEnums.LegacyValues constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }
    }

    public enum CHType {
        THIRD_PARTY_DC("3rdPartyDC"),
        FSV_SUPPLIER("FsvSupplier"),
        CON_STORE("ConStore"),
        DIRECT_SUPPLIER("DirectSupplier"),
        ECOMM_STORE("ECommStore"),
        HOLDING_CENTRE("HoldingCentre"),
        ECOM_DC("EComDC"),
        INTERNATIONAL_CM_STORE("InternationalCMStore"),
        INTERNATIONAL_DC("InternationalDC"),
        INTERNATIONAL_WHOLESALE_STORE("InternationalWholesaleStore"),
        NATIONAL_DC("NationalDC"),
        OUTLET_DC("OutletDC"),
        OUTLET_STORE("OutletStore"),
        REGIONAL_DC("RegionalDC"),
        MAINCHAIN_STORE("MainchainStore"),
        INTERNATIONAL_WHOLESALE_ACCOUNT("InternationalWholesaleAccount"),
        INTERNATIONAL_CROSSDOCK("InternationalCrossDock"),
        PORT("Port"),
        FOODS_SITE("FoodsSite"),
        INTERNATIONAL_HUB("InternationalHub");

        private final String value;

        private static final Map<String, CHType> CONSTANTS = new HashMap<>();

        static {
            Arrays.stream(values()).forEach(constant -> CONSTANTS.put(constant.value, constant));
        }

        CHType(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }

        public static CHType fromValue(final String value) {
            final CHType constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }
    }

    public enum FoodType {

        TRADING_STORE("tradingStore"),
        CHILLED_AND_AMBIENT_DC("chilledAndAmbientDC"),
        NON_TRADING_STORE("nonTradingStore"),
        FROZEN_DC("frozenDC"),
        LONG_LIFE_DC("longLifeDC"),
        EXPORT_DC("exportDC");

        private final String value;

        private static final Map<String, FoodType> CONSTANTS = new HashMap<>();

        static {
            Arrays.stream(values()).forEach(constant -> CONSTANTS.put(constant.value, constant));
        }

        FoodType(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }

        public static FoodType fromValue(final String value) {
            final FoodType constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }
    }

    public enum LocationType {

        AMBIENT_ONLY_DC("Ambient Only DC"),
        BP_STORE("BP Store"),
        CAFE("Cafe"),
        CATERING_FACILITY("Catering Facility"),
        CHILLED_AND_AMBIENT("Chilled & Ambient"),
        COMPUTER_CENTRE("Computer Centre"),
        CONSOLIDATION_DC("Consolidation DC"),
        CONSOLIDATION_STORE("Consolidation Store"),
        E_COMM("E-Comm"),
        FOOD_OUTLET("Food Part in Outlet"),
        FOOD_SAMPLE("Food Sample"),
        FRN_COUNTRY("Frn Partner Country"),
        FRN_LINE("Frn Prtn Full Line"),
        FRN_FOOD("Frn Prtn Simply Food"),
        FROZEN_DC("Frozen DC"),
        FULL_LINE("Full Line"),
        HEAD_OFFICE("Head Office"),
        HOME_STORE("Home Store"),
        HONG_KONG_STORE("Hong Kong Store"),
        INTERNAL_DC("Intern'l DC (Export)"),
        IRELAND_FULL_LINE("Ireland - Full Line"),
        IRELAND_SIMPLY_FD("Ireland - Simply Fd"),
        MOTO("MOTO (Simply Food)"),
        NDC("NDC"),
        OUTLET_PART("Outlet Part - GM"),
        OUTLET_STORE("Outlet Store"),
        SATELLITE("Satellite"),
        SIMPLY_FOOD("Simply Food"),
        SSP_AIR("SSP Air (Simply)"),
        SSP_RAIL("SSP Rail (Simply)"),
        WAREHOUSE("Warehouse"),
        IT_OPERATIONS("IT Operations"),
        STORE_TEST_RIG("Store Test Rig"),
        MAIL_ORDER("Mail Order"),
        REGIONAL_CENTRE("Regional Centre"),
        GM_SAMPLE("GM Sample"),
        TEMP_NO("Temp No. Stores Fin"),
        EVENT("Event"),
        CLOSED("Closed"),
        SSP_HOSPITALS("SSP Hospitals"),
        CHINA_STORE("China Store"),
        INDIA_STORE("India Store"),
        INTL_FRANCH("Intl Franch Warehous"),
        OVERSEAS_DC("Overseas DC"),
        REPROCESSOR("Reprocessor"),
        DELI("Deli"),
        IN_STORE_CAFE("In-store Cafe"),
        RESTAURANT("Restaurant"),
        KITCHEN("Kitchen"),
        HOT_FOOD_MOVE("Hot Food on the Move"),
        HOT_FOOD_POD("Hot Food on Move POD"),
        FRANCE("France - Full Line"),
        PER_UNA_DC("Per Una DC"),
        OUTLETS_ONLY_DC("Outlets Only DC"),
        INTERNATIONAL_STORE("International Store"),
        NL_FULL_LINE("NL - Full Line"),
        WH_SMITH("WH Smith"),
        COMPASS_UK("Compass UK"),
        RELAY_FRANCE("Relay France"),
        NS_STATIONS("NS Stations"),
        GIFT_CARD_PARTNER("Gift Card Partner"),
        BP_NETHERLANDS("BP Netherlands"),
        FSV_LOCATIONS("FSV Locations"),
        SFH_INVEST("S.F.H Invest"),
        MNS_BELGIUM("M&S Belgium"),
        TOURVEST_INFLIGHT("Tourvest Inflight"),
        WHS_HIGH_STREET("WH Smith High Street"),
        WHS_TRAVEL_STORES("WHS Travel Stores"),
        OCADO_LIMITED("Ocado Limited"),
        POS_RETAIL_REF("POS Retail Ref"),
        NOT_DEFINED(LocationEnums.NOT_DEFINED);

        private final String value;

        private static final Map<String, LocationType> CONSTANTS = new HashMap<>();

        static {
            Arrays.stream(values()).forEach(constant -> CONSTANTS.put(constant.value, constant));
        }

        LocationType(final String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return this.value;
        }

        @JsonValue
        public String value() {
            return this.value;
        }

        public static LocationType fromValue(final String value) {
            final LocationType constant = CONSTANTS.get(value);
            if (constant == null) {
                throw new IllegalArgumentException(value);
            } else {
                return constant;
            }
        }
    }
}
