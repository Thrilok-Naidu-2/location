package com.marksandspencer.location.domain.wrappers;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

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

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final StockMaintainIndicator stockMaintainIndicator = (StockMaintainIndicator) o;

        return new EqualsBuilder()
                .append(indicator, stockMaintainIndicator.indicator)
                .append(nodeId, stockMaintainIndicator.nodeId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(nodeId)
                .append(indicator)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "StockMaintainIndicator{"
                + "nodeId='" + nodeId + '\''
                + ", indicator=" + indicator
                + '}';
    }

}
