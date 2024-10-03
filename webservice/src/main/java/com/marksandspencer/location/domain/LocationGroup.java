package com.marksandspencer.location.domain;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.marksandspencer.location.domain.group.enums.ParentGroupID;
import com.marksandspencer.location.domain.group.enums.ParentGroupName;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({"locationGroupId", "parentGroups"})
@Document(collection = "#{@applicationConfig.getLocationGroupCollection()}")
public class LocationGroup {

    @Id
    @JsonProperty("ID")
    @Schema(description = "GLN of the associated locations. The value in the SAP interfaces in 4 digit SAP codes, which need converting to GLN. Sap Site code is from I0006/E1OCLFM/OBJEK")
    private String locationGroupId;

    @JsonProperty
    @Schema(description = "Retrieve only groups, where the parentGroup is  ZFIDIV, ZGMDIV, ZGMARE, ZGMSOC, ZFDPE, ZGMCCL, ZFDCS, ZFDMG, ZFDDRS")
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
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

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
        @Schema(description = "Mapped from I0006/E1OCLFM/E1KSSKM/Z1MD_E1KSSKM001/KLAGR   Defines the link to any site groups. Map only following groups ZFIDIV to type Finance Division, ZGMDIV to Division, "
                + "ZGMARE to Area, ZGMSOC to shape of chain, ZFDPE to promotion ends, ZGMCCL to store class. ZFDCS to Foods Shape of Chain, ZFDMG to minimum sales price, ZFDDRS to DRS Scheme")
        private ParentGroupID parentGroupId;

        @JsonProperty
        @Schema(description = "Name of above group, by converting the ID into the enumerated list")
        private ParentGroupName name;

        @JsonProperty
        @Schema(description = "List of groups attached to the store group. Normally the location will have one, but could be more")
        private List<Group> groups;

        public ParentGroupID getParentGroupId() {
            return parentGroupId;
        }

        public void setParentGroupId(ParentGroupID parentGroupId) {
            this.parentGroupId = parentGroupId;
        }

        public ParentGroupName getName() {
            return name;
        }

        public void setName(ParentGroupName name) {
            this.name = name;
        }

        public List<Group> getGroups() {
            return groups;
        }

        public void setGroups(List<Group> groups) {
            this.groups = groups;
        }

        @Override
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }

            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            final ParentGroup parentGroup = (ParentGroup) o;

            return new EqualsBuilder()
                    .append(parentGroupId, parentGroup.parentGroupId)
                    .append(name, parentGroup.name)
                    .append(groups, parentGroup.groups)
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
        public boolean equals(final Object o) {
            if (this == o) {
                return true;
            }

            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            final Group group = (Group) o;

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
}
