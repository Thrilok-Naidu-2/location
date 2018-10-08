package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.marksandspencer.extractor.domain.common.GroupIdTime;
import com.marksandspencer.extractor.domain.common.ParentGroupType;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoDeserializer;
import com.marksandspencer.utils.json.serializer.CustomInstantIsoSerializer;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;


@JsonInclude(JsonInclude.Include.NON_NULL)
@Document(collection = "#{applicationConfig.getLocationsGroupsCollectionName()}")
public class GlnLocationGroups {

    @Id
    private String id;

    @JsonSerialize(using = CustomInstantIsoSerializer.class)
    @JsonDeserialize(using = CustomInstantIsoDeserializer.class)
    private Instant lastUpdatedSource;

    @LastModifiedDate
    private Instant lastUpdated;

    private String messageId;

    private List<String> offsets;

    private String idocNumber;

    private List<ParentGroup> parentGroups;

    private List<ParentGroup> deletedParentGroups;

    private List<GroupIdTime> deletedGroupIdTimeList;

    private List<GroupIdTime> createdGroupIdTimeList;

    public static class ParentGroup {

        private ParentGroupType parentGroupId;


        private String name;

        private List<Group> groups;

        public static class Group {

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
            public boolean equals(Object o) {
                if (this == o) return true;

                if (o == null || getClass() != o.getClass()) return false;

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

        public ParentGroupType getParentGroupId() {
            return parentGroupId;
        }

        public void setParentGroupId(ParentGroupType parentGroupId) {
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
            if (this == o) return true;

            if (o == null || getClass() != o.getClass()) return false;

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


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Instant getLastUpdatedSource() {
        return lastUpdatedSource;
    }

    public void setLastUpdatedSource(Instant lastUpdatedSource) {
        this.lastUpdatedSource = lastUpdatedSource;
    }

    public Instant getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(Instant lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public List<String> getOffsets() {
        return offsets;
    }

    public void setOffsets(final List<String> offsets) {
        this.offsets = offsets;
    }

    public String getIdocNumber() {
        return idocNumber;
    }

    public void setIdocNumber(final String idocNumber) {
        this.idocNumber = idocNumber;
    }

    public List<ParentGroup> getParentGroups() {
        return parentGroups;
    }

    public void setParentGroups(List<ParentGroup> parentGroups) {
        this.parentGroups = parentGroups;
    }

    public List<ParentGroup> getDeletedParentGroups() {
        return deletedParentGroups;
    }

    public void setDeletedParentGroups(List<ParentGroup> deletedParentGroups) {
        this.deletedParentGroups = deletedParentGroups;
    }

    public List<GroupIdTime> getDeletedGroupIdTimeList() {
        return deletedGroupIdTimeList;
    }

    public void setDeletedGroupIdTimeList(List<GroupIdTime> deletedGroupIdTimeList) {
        this.deletedGroupIdTimeList = deletedGroupIdTimeList;
    }

    public List<GroupIdTime> getCreatedGroupIdTimeList() {
        return createdGroupIdTimeList;
    }

    public void setCreatedGroupIdTimeList(List<GroupIdTime> createdGroupIdTimeList) {
        this.createdGroupIdTimeList = createdGroupIdTimeList;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        GlnLocationGroups that = (GlnLocationGroups) o;

        return new EqualsBuilder()
                .append(id, that.id)
                .append(lastUpdatedSource, that.lastUpdatedSource)
                .append(messageId, that.messageId)
                .append(parentGroups, that.parentGroups)
                .append(idocNumber, that.idocNumber)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(id)
                .append(lastUpdatedSource)
                .append(messageId)
                .append(parentGroups)
                .append(idocNumber)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("id", id)
                .append("lastUpdatedSource", lastUpdatedSource)
                .append("lastUpdated", lastUpdated)
                .append("messageId", messageId)
                .append("offset", offsets)
                .append("idocNumber", idocNumber)
                .append("parentGroups", parentGroups)
                .toString();
    }
}
