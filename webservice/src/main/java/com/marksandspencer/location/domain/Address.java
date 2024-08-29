package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Part of the Location object.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "city",
        "postcode",
        "country",
        "addressLine"
        })
@Document(collection = "Address")
public class Address {

    @JsonProperty
    @Schema(description = "Mapping I005/Site/Contacts/PostalAddress/City")
    private String city;

    @JsonProperty
    @Schema(description = "Mapping I005/Site/Contacts/CompanyPostalCode")
    private String postcode;

    @JsonProperty
    @Schema(description = "Definition of country where characteristics apply ISO 2 digit. Mapping I005/Site/Contacts/PostalAddress/CtryCode")
    private String country;

    @JsonProperty
    @Schema(description = "House name, number and road. Mapping I005/Site/Contacts/PostalAddress/Street")
    private String addressLine;

    public String getCity() {
        return city;
    }

    public void setCity(final String city) {
        this.city = city;
    }

    public String getPostcode() {
        return postcode;
    }

    public void setPostcode(final String postcode) {
        this.postcode = postcode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(final String country) {
        this.country = country;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public void setAddressLine(final String addressLine) {
        this.addressLine = addressLine;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final Address address = (Address) o;

        return new EqualsBuilder()
                .append(city, address.city)
                .append(postcode, address.postcode)
                .append(country, address.country)
                .append(addressLine, address.addressLine)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(city)
                .append(postcode)
                .append(country)
                .append(addressLine)
                .toHashCode();
    }

    @Override
    public String toString() {
        return "Address{"
                + "city='"
                + city
                + '\''
                + ", postcode='"
                + postcode
                + '\''
                + ", country='"
                + country
                + '\''
                + ", addressLine='"
                + addressLine
                + '\''
                + '}';
    }
}