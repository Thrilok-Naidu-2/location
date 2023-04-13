package com.marksandspencer.extractor.domain.common;

import com.marksandspencer.utils.logging.LoggingConstants;

public enum ParentGroupType {
    ZFIDIV("FinanceDivision"),
    ZGMDIV("Division"),
    ZGMARE("Area"),
    ZGMSOC("ShapeOfChain"),
    ZFDPE("PromotionEnds"),
    ZGMCCL("StoreClass"),
    ZFDCS("FoodsShapeOfChain"),
    ZFDMG("MinimumSalesPrice"),
    ZFDDRS("DRSScheme"),
    NOTDEF(LoggingConstants.STRING_NOT_DEFINED);

    private String parentGourpName;

    private ParentGroupType(String parentGourpName) {
        this.parentGourpName = parentGourpName;
    }

    public String getParentGourpName() {
        return parentGourpName;
    }
}
