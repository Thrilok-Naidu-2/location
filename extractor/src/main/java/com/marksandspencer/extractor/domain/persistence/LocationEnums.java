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
}
