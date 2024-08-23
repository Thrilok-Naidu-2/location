package com.marksandspencer.stack.domain.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class StockMaintainIndicator {

    @JsonProperty
    private String nodeId;

    @JsonProperty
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
