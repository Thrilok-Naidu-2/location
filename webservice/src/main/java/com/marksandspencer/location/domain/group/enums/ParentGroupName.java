package com.marksandspencer.location.domain.group.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ParentGroupName {
    FinanceDivision,
    Division,
    Area,
    StoreClass,
    ShapeOfChain,
    PromotionEnds,
    FoodsShapeOfChain,
    MinimumSalesPrice,
    DRSScheme,
    NotDefined;

    @Override
    public String toString() {
        return this.name();
    }

    @JsonValue
    public String value() {
        return this.name();
    }
}
