package com.marksandspencer.location.domain.location.times.ui;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.commons.lang3.builder.ToStringBuilder;


@JsonPropertyOrder({
        "facilityId",
        "facilityName"
        })
public class FacilitiesUI {

    @JsonProperty
    private String facilityId;

    @JsonProperty
    private String facilityName;


    public FacilitiesUI() {
    }

    public FacilitiesUI(final String facilityId, final String facilityName) {
        this.facilityId = facilityId;
        this.facilityName = facilityName;
    }

    public String getFacilityId() {
        return facilityId;
    }

    public void setFacilityId(String facilityId) {
        this.facilityId = facilityId;
    }

    public String getFacilityName() {
        return facilityName;
    }

    public void setFacilityName(String facilityName) {
        this.facilityName = facilityName;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final FacilitiesUI that = (FacilitiesUI) o;

        return new EqualsBuilder()
                .append(facilityId, that.facilityId)
                .append(facilityName, that.facilityName)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(facilityId)
                .append(facilityName)
                .toHashCode();
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("facilityId", facilityId)
                .append("facilityName", facilityName)
                .toString();
    }


}
