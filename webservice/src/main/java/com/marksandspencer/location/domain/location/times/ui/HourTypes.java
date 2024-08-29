package com.marksandspencer.location.domain.location.times.ui;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "hourTypeId",
        "hourTypeName",
        "coreHours",
        "specialHours"
        })
public class HourTypes {

    @JsonProperty
    private String hourTypeId;

    @JsonProperty
    private String hourTypeName;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<CoreHours> coreHours;

    @JsonProperty
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<SpecialHours> specialHours;


    public HourTypes() {
    }

    public HourTypes(final String hourTypeId, final String hourTypeName, final List<CoreHours> coreHours, final List<SpecialHours> specialHours) {
        this.hourTypeId = hourTypeId;
        this.hourTypeName = hourTypeName;
        this.coreHours = coreHours;
        this.specialHours = specialHours;
    }


    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final HourTypes that = (HourTypes) o;

        return new EqualsBuilder()
                .append(hourTypeId, that.hourTypeId)
                .append(hourTypeName, that.hourTypeName)
                .append(coreHours, that.coreHours)
                .append(specialHours, that.specialHours)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(hourTypeId)
                .append(hourTypeName)
                .append(coreHours)
                .append(specialHours)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("hourTypeId", hourTypeId)
                .append("hourTypeName", hourTypeName)
                .append("coreHours", coreHours)
                .append("specialHours", specialHours)
                .toString();
    }


    public List<CoreHours> getCoreHours() {
        return coreHours;
    }

    public void setCoreHours(List<CoreHours> coreHours) {
        this.coreHours = coreHours;
    }

    public List<SpecialHours> getSpecialHours() {
        return specialHours;
    }

    public void setSpecialHours(List<SpecialHours> specialHours) {
        this.specialHours = specialHours;
    }

    public String getHourTypeId() {
        return hourTypeId;
    }

    public void setHourTypeId(String hourTypeId) {
        this.hourTypeId = hourTypeId;
    }

    public String getHourTypeName() {
        return hourTypeName;
    }

    public void setHourTypeName(String hourTypeName) {
        this.hourTypeName = hourTypeName;
    }
}
