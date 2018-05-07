package com.marksandspencer.location.domain;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"locationGroupId", "parentGroups"})
@Document(collection = "#{applicationConfig.getLocationGroupCollection()}")
public class LocationGroup {

    @Id
    @JsonProperty("ID")
    private String locationGroupId;

    @JsonProperty
    private List<ParentGroup> parentGroups;

    public String getLocationGroupId() {
        return locationGroupId;
    }

    public void setLocationGroupId(String locationGroupId) {
        this.locationGroupId = locationGroupId;
    }

    public List<ParentGroup> getParentGroups() {
        return parentGroups;
    }

    public void setParentGroups(List<ParentGroup> parentGroups) {
        this.parentGroups = parentGroups;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final LocationGroup location = (LocationGroup) o;

        return new EqualsBuilder()
                .append(locationGroupId, location.locationGroupId)
                .append(parentGroups, location.parentGroups)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locationGroupId)
                .append(parentGroups)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("locationGroupId", locationGroupId)
                .append("parentGroups", parentGroups)
                .toString();
    }

    public static class ParentGroup {

        @JsonProperty
        private GroupEnums.ParentGroupID parentGroupId;

        @JsonProperty
        private GroupEnums.ParentGroupName name;

        @JsonProperty
        private List<Group> groups;

        public GroupEnums.ParentGroupID getParentGroupId() {
            return parentGroupId;
        }

        public void setParentGroupId(GroupEnums.ParentGroupID parentGroupId) {
            this.parentGroupId = parentGroupId;
        }

        public GroupEnums.ParentGroupName getName() {
            return name;
        }

        public void setName(GroupEnums.ParentGroupName name) {
            this.name = name;
        }

        public List<Group> getGroups() {
            return groups;
        }

        public void setGroups(List<Group> groups) {
            this.groups = groups;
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
        public String toString() {
            return new ToStringBuilder(this)
                    .append("groupId", groupId)
                    .append("name", name)
                    .toString();
        }
    }
}
