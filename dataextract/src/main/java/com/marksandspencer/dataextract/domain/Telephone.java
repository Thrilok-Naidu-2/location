package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import org.apache.commons.lang3.builder.EqualsBuilder;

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
public class Telephone {

    @JsonProperty
    private String phoneNumber;

    @JsonProperty
    private String phoneType;

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(final String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneType() {
        return phoneType;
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
}