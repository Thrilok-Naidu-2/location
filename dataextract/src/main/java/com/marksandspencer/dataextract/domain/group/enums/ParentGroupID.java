package com.marksandspencer.dataextract.domain.group.enums;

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


    private String parentGroupName;

    ParentGroupID(String parentGroupName) {
        this.parentGroupName = parentGroupName;
    }

    public String getParentGroupName() {
        return parentGroupName;
    }

}
