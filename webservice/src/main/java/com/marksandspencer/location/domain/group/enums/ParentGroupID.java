package com.marksandspencer.location.domain.group.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum ParentGroupID {
    ZFIDIV,
    ZGMDIV,
    ZGMARE,
    ZGMSOC,
    ZFDPE,
    ZGMCCL,
    ZFDCS,
    ZFDMG,
    ZFDDRS;

    @JsonValue
    public String value() {
        return this.name();
    }
}
