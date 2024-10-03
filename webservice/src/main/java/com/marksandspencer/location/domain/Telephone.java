package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "phoneNumber",
        "phoneType"
        })
public class Telephone {
    @JsonProperty
    @Schema(description = "Mapping I005/Site/Contacts/TelephoneNo")
    private String phoneNumber;

    @JsonProperty
    @Schema(description = "Type of phone,office, home")
    private String phoneType;

    public String getPhoneNumber() {
        return this.phoneNumber;
    }

    public void setPhoneNumber(final String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneType() {
        return this.phoneType;
    }

    public void setPhoneType(final String phoneType) {
        this.phoneType = phoneType;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final Telephone telephone = (Telephone) o;

        return new EqualsBuilder()
                .append(phoneNumber, telephone.phoneNumber)
                .append(phoneType, telephone.phoneType)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(phoneNumber)
                .append(phoneType)
                .toHashCode();

    }

    @Override
    public String toString() {
        return "Telephone{"
                + "phoneNumber='"
                + phoneNumber
                + '\''
                + "phoneType="
                + phoneType
                + '\''
                + '}';
    }
}
