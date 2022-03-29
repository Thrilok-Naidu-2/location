package com.marksandspencer.extractor.domain;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.extractor.domain.enums.ParentGroupID;
import org.apache.commons.lang3.builder.EqualsBuilder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


import java.util.List;

public class ParentGroup {

    @JsonProperty
    @Schema(description = "Mapped from I0006/E1OCLFM/E1KSSKM/Z1MD_E1KSSKM001/KLAGR   Defines the link to any site groups. Map only following groups ZFIDIV to type Finance Division, ZGMDIV to Division, "
            + "ZGMARE to Area, ZGMSOC to shape of chain, ZFDPE to promotion ends, ZGMCCL to store class. ZFDCS to Foods Shape of Chain, ZFDMG to minimum sales price")
    private ParentGroupID parentGroupId;

    @JsonProperty
    @Schema(description = "Name of above group, by converting the ID into the enumerated list")
    private String name;

    @JsonProperty
    @Schema(description = "List of groups attached to the store group. Normally the location will have one, but could be more")
    private List<Group> groups;

    public static class Group {

        @JsonProperty
        @Schema(description = "Defines the group node ID. Mapped from I0006/E1OCLFM/E1KSSKM/CLASS")
        private String groupId;

        @JsonProperty
        @Schema(description = "I0006/E1KLAHM/E1SWORM/KSCHL ,Where I0006/E1KLAHM/E1SWORM/SPRAS_ISO = \"EN\" and I0006/E1KLAHM/E1SWORM/KLPOS> = \"01\"")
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

