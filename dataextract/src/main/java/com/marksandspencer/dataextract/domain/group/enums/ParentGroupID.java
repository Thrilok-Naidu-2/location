package com.marksandspencer.dataextract.domain.group.enums;

import com.fasterxml.jackson.annotation.JsonValue;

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
