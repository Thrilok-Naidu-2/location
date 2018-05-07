package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonValue;
import com.marksandspencer.utils.logging.LoggingConstants;

public class GroupEnums {

    public static final String NOT_DEFINED = LoggingConstants.STRING_NOT_DEFINED;

    public enum ParentGroupID {

        ZFIDIV,
        ZGMDIV,
        ZGMARE,
        ZGMSOC,
        ZFDPE,
        ZGMCCL,
        ZFDCS;

        @JsonValue
        public String value() {
            return this.name();
        }
    }

    public enum ParentGroupName {

        FINANCE_DIVISION("FinanceDivision"),
        DIVISION("Division"),
        AREA("Area"),
        STORE_CLASS("StoreClass"),
        SHAPE_OF_CHAIN("ShapeOfChain"),
        PROMOTION_ENDS("PromotionEnds"),
        FOODS_SHAPE_OF_CHAIN("FoodsShapeOfChain"),
        NOT_DEFINED(LoggingConstants.STRING_NOT_DEFINED);

        private final String value;

        private ParentGroupName(final String value) {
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


    }
}
