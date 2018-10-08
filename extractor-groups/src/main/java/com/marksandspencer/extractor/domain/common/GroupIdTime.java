package com.marksandspencer.extractor.domain.common;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.Instant;

public class GroupIdTime {
    private String groupId;

    private Instant updatedTime;

    public GroupIdTime(String groupId, Instant updatedTime) {
        this.groupId = groupId;
        this.updatedTime = updatedTime;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public Instant getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(Instant updatedTime) {
        this.updatedTime = updatedTime;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        GroupIdTime that = (GroupIdTime) o;

        return new EqualsBuilder()
                .append(groupId, that.groupId)
                .append(updatedTime, that.updatedTime)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(groupId)
                .append(updatedTime)
                .toHashCode();
    }
}
