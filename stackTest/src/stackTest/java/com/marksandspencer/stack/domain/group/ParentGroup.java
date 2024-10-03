package com.marksandspencer.stack.domain.group;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.stack.domain.group.enums.ParentGroupID;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

public class ParentGroup {

    @JsonProperty
    private ParentGroupID parentGroupId;

    @JsonProperty
    private String name;

    @JsonProperty
    private List<Group> groups;

    public static class Group {

        @JsonProperty
        private String groupId;

        @JsonProperty
        private String name;

        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }


        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }

            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            Group group = (Group) o;

            return new EqualsBuilder()
                    .append(groupId, group.groupId)
                    .append(name, group.name)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(groupId)
                    .append(name)
                    .toHashCode();
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("groupId", groupId)
                    .append("name", name)
                    .toString();
        }
    }

    public ParentGroupID getParentGroupId() {
        return parentGroupId;
    }

    public void setParentGroupId(ParentGroupID parentGroupId) {
        this.parentGroupId = parentGroupId;
        this.name = parentGroupId == null ? null : parentGroupId.getParentGourpName();
    }

    public String getName() {
        return this.name;
    }

    public List<Group> getGroups() {
        return groups;
    }

    public void setGroups(List<Group> groups) {
        this.groups = groups;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        ParentGroup that = (ParentGroup) o;

        return new EqualsBuilder()
                .append(parentGroupId, that.parentGroupId)
                .append(name, that.name)
                .append(groups, that.groups)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(parentGroupId)
                .append(name)
                .append(groups)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("parentGroupId", parentGroupId)
                .append("name", name)
                .append("groups", groups)
                .toString();
    }
}

