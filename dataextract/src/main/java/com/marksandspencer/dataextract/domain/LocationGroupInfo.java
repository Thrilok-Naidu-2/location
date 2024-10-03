package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.dataextract.domain.group.enums.ParentGroupID;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;

import java.util.List;

@JsonPropertyOrder({"locations", "groupRelationships"})
public class LocationGroupInfo {

    private List<LocationGroup> locations;

    private List<LocationGroupMaster> groupRelationships;

    public List<LocationGroup> getLocations() {
        return locations;
    }

    public void setLocations(List<LocationGroup> locations) {
        this.locations = locations;
    }

    public List<LocationGroupMaster> getGroupRelationships() {
        return groupRelationships;
    }

    public void setGroupRelationships(List<LocationGroupMaster> groupRelationships) {
        this.groupRelationships = groupRelationships;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("locations", locations)
                .append("groupRelationships", groupRelationships)
                .toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        LocationGroupInfo that = (LocationGroupInfo) o;
        return new EqualsBuilder()
                .append(locations, that.locations)
                .append(groupRelationships, that.groupRelationships)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(locations)
                .append(groupRelationships)
                .toHashCode();
    }

    public static class LocationGroup {

        private String id;

        private List<GroupId> groups;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public List<GroupId> getGroups() {
            return groups;
        }

        public void setGroups(List<GroupId> groups) {
            this.groups = groups;
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("id", id)
                    .append("groups", groups)
                    .toString();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            LocationGroup that = (LocationGroup) o;
            return new EqualsBuilder()
                    .append(id, that.id)
                    .append(groups, that.groups)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(id)
                    .append(groups)
                    .toHashCode();
        }
    }

    public static class GroupId {

        private String groupId;

        private ParentGroupID parentGroupId;

        public String getGroupId() {
            return groupId;
        }

        public void setGroupId(String groupId) {
            this.groupId = groupId;
        }

        public ParentGroupID getParentGroupId() {
            return parentGroupId;
        }

        public void setParentGroupId(ParentGroupID parentGroupId) {
            this.parentGroupId = parentGroupId;
        }

        @Override
        public String toString() {
            return new ToStringBuilder(this)
                    .append("groupId", groupId)
                    .append("parentGroupId", parentGroupId)
                    .toString();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            GroupId that = (GroupId) o;
            return new EqualsBuilder()
                    .append(groupId, that.groupId)
                    .append(parentGroupId, that.parentGroupId)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(groupId)
                    .append(parentGroupId)
                    .toHashCode();
        }
    }

    public static class LocationGroupMaster {

        @Id
        private ParentGroupID parentGroup;

        private String name;

        private List<Group> groups;

        public ParentGroupID getParentGroup() {
            return parentGroup;
        }

        public void setParentGroup(ParentGroupID parentGroup) {
            this.parentGroup = parentGroup;
        }

        public String getName() {
            return parentGroup != null ? parentGroup.getParentGroupName() : name;
        }

        public void setName(String name) {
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
                    .append("parentGroup", parentGroup)
                    .append("name", name)
                    .append("groups", groups)
                    .toString();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            LocationGroupMaster that = (LocationGroupMaster) o;
            return new EqualsBuilder()
                    .append(parentGroup, that.parentGroup)
                    .append(this.getName(), that.getName())
                    .append(groups, that.groups)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(parentGroup)
                    .append(getName())
                    .append(groups)
                    .toHashCode();
        }
    }

    @JsonPropertyOrder({"id", "name"})
    public static class Group {

        @JsonProperty("id")
        private String groupId;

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
                    .append("id", groupId)
                    .append("name", name)
                    .toString();
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            Group that = (Group) o;
            return new EqualsBuilder()
                    .append(groupId, that.groupId)
                    .append(name, that.name)
                    .isEquals();
        }

        @Override
        public int hashCode() {
            return new HashCodeBuilder(17, 37)
                    .append(groupId)
                    .append(name)
                    .toHashCode();
        }
    }
}