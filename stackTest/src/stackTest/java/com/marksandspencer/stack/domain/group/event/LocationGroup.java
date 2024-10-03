package com.marksandspencer.stack.domain.group.event;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.stack.domain.group.ParentGroup;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"locationId", "parentGroups"})
public class LocationGroup {

    @JsonProperty("ID")
    private String locationId;

    @JsonProperty
    private List<ParentGroup> parentGroups;

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public List<ParentGroup> getParentGroups() {
        return parentGroups;
    }

    public void setParentGroups(List<ParentGroup> parentGroups) {
        this.parentGroups = parentGroups;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final LocationGroup location = (LocationGroup) o;

        return new EqualsBuilder()
                .append(locationId, location.locationId)
                .append(parentGroups, location.parentGroups)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locationId)
                .append(parentGroups)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("locationGroupId", locationId)
                .append("parentGroups", parentGroups)
                .toString();
    }
}