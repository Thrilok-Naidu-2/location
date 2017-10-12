package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.google.common.hash.HashCode;
import org.apache.commons.lang.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Document;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

import org.apache.commons.lang.builder.EqualsBuilder;


@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "phoneNumber",
        "phoneType"
})
@XmlType(propOrder = {
        "phoneNumber",
        "phoneType"
})
@XmlRootElement(name = "telephone")
@Document(collection = "Telephone")
public class Telephone {
    @JsonProperty
    private String phoneNumber;

    @JsonProperty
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
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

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
