package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.thoughtworks.xstream.annotations.XStreamAlias;

public class LocationHierarchy {

    @JsonProperty
    @XStreamAlias("HierarchyId")
    private String hierarchyId;

    @JsonProperty
    @XStreamAlias("HierarchyNodeId")
    private String hierarchyNodeId;

    public String getHierarchyId() {
        return hierarchyId;
    }

    public void setHierarchyId(final String hierarchyId) {
        this.hierarchyId = hierarchyId;
    }

    public String getHierarchyNodeId() {
        return hierarchyNodeId;
    }

    public void setHierarchyNodeId(final String hierarchyNodeId) {
        this.hierarchyNodeId = hierarchyNodeId;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final LocationHierarchy that = (LocationHierarchy) o;

        if (getHierarchyId() != null ? !getHierarchyId().equals(that.getHierarchyId()) : that.getHierarchyId() != null) {
            return false;
        }
        return getHierarchyNodeId() != null ? getHierarchyNodeId().equals(that.getHierarchyNodeId()) : that.getHierarchyNodeId() == null;
    }

    @Override
    public int hashCode() {
        int result = getHierarchyId() != null ? getHierarchyId().hashCode() : 0;
        result = 31 * result + (getHierarchyNodeId() != null ? getHierarchyNodeId().hashCode() : 0);
        return result;
    }

    @Override
    public String toString() {
        return "LocationHierarchy{"
                + "hierarchyId='" + hierarchyId + '\''
                + ", hierarchyNodeId='" + hierarchyNodeId + '\''
                + '}';
    }
}
