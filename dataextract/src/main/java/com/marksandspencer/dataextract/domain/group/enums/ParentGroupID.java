package com.marksandspencer.dataextract.domain.group.enums;

public enum ParentGroupID {
    ZFIDIV("FinanceDivision"),
    ZGMDIV("Division"),
    ZGMARE("Area"),
    ZGMSOC("shapeOfChain"),
    ZFDPE("PromotionEnds"),
    ZGMCCL("StoreClass"),
    ZFDCS("FoodsShapeOfChain"),
    ZF9("MinimumSalesPrice"),
    NOTDEF("NotDefined");


    private String parentGroupName;

    ParentGroupID(String parentGroupName) {
        this.parentGroupName = parentGroupName;
    }

    public String getParentGroupName() {
        return parentGroupName;
    }

}
