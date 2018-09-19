package com.marksandspencer.extractor.domain.persistence;

import com.marksandspencer.utils.logging.LoggingConstants;

public enum ParentGroupType {
    ZFIDIV("FinanceDivision"),
    ZGMDIV("Division"),
    ZGMARE("Area"),
    ZGMSOC("shapeOfChain"),
    ZFDPE("PromotionEnds"),
    ZGMCCL("StoreClass"),
    ZFDCS("FoodsShapeOfChain"),
    ZFDMG("MinimumSalesPrice"),
    NOTDEF(LoggingConstants.STRING_NOT_DEFINED);

    private String parentGourpName;

    private ParentGroupType(String parentGourpName) {
        this.parentGourpName = parentGourpName;
    }

    public String getParentGourpName() {
        return parentGourpName;
    }
}
