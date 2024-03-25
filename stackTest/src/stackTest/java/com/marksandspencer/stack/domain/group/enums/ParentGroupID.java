package com.marksandspencer.stack.domain.group.enums;


public enum ParentGroupID {
    ZFIDIV("FinanceDivision"),
    ZGMDIV("Division"),
    ZGMARE("Area"),
    ZGMSOC("ShapeOfChain"),
    ZFDPE("PromotionEnds"),
    ZGMCCL("StoreClass"),
    ZFDCS("FoodsShapeOfChain"),
    ZFDMG("MinimumSalesPrice"),
    ZFDDRS("DRSScheme"),
    NOTDEF("NotDefined");


    private String parentGourpName;

    private ParentGroupID(String parentGourpName) {
        this.parentGourpName = parentGourpName;
    }

    public String getParentGourpName() {
        return parentGourpName;
    }

}
