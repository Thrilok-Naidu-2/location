package com.marksandspencer.extractor.domain.wrapper;

import com.marksandspencer.extractor.domain.common.ParentGroupType;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;

public class LocationGroupMessage {

    private String locationGroupId;

    private String locationGroupName;

    private ParentGroupType parentGroupId;

    private Instant lastUpdatedSource;

    private CrudOperation status;

    private CrudOperation operation;

    public String getLocationGroupId() {
        return locationGroupId;
    }

    public void setLocationGroupId(String locationGroupId) {
        this.locationGroupId = locationGroupId;
    }

    public String getLocationGroupName() {
        return locationGroupName;
    }

    public void setLocationGroupName(String locationGroupName) {
        this.locationGroupName = locationGroupName;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public ParentGroupType getParentGroupId() {
        return parentGroupId;
    }

    public void setParentGroupId(ParentGroupType parentGroupId) {
        this.parentGroupId = parentGroupId;
    }

    public CrudOperation getOperation() {
        return operation;
    }

    public CrudOperation getStatus() {
        return status;
    }

    public void setStatus(CrudOperation status) {
        this.status = status;
    }

    public void setOperation(CrudOperation operation) {
        this.operation = operation;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        LocationGroupMessage that = (LocationGroupMessage) o;

        return new EqualsBuilder()
                .append(locationGroupId, that.locationGroupId)
                .append(locationGroupName, that.locationGroupName)
                .append(parentGroupId, that.parentGroupId)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locationGroupId)
                .append(locationGroupName)
                .append(parentGroupId)
                .toHashCode();
    }
}
