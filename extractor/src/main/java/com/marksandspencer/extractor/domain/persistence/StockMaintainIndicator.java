package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class StockMaintainIndicator {

    private String nodeId;

    private Boolean indicator;

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(final String nodeId) {
        this.nodeId = nodeId;
    }

    public Boolean isIndicator() {
        return indicator;
    }

    public void setIndicator(final Boolean indicator) {
        this.indicator = indicator;
    }
}
