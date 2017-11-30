package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;

import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "bakery",
        "deli",
        "patisserie",
        "coffeeShop",
        "newSellingChannel",
        "customerOrdering",
        "hotFoodSeating",
        "tillPointScales"

})
@XmlType(propOrder = {
        "bakery",
        "deli",
        "patisserie",
        "coffeeShop",
        "newSellingChannel",
        "customerOrdering",
        "hotFoodSeating",
        "tillPointScales"
})
@XmlRootElement(name = "facilities")
public class Facilities {

    @JsonProperty
    private boolean bakery;

    @JsonProperty
    private boolean deli;

    @JsonProperty
    private boolean patisserie;

    @JsonProperty
    private boolean coffeeShop;

    @JsonProperty
    private boolean newSellingChannel;

    @JsonProperty
    private boolean customerOrdering;

    @JsonProperty
    private boolean hotFoodSeating;

    @JsonProperty
    private boolean tillPointSales;

    public boolean getBakery() {
        return bakery;
    }

    public void setBakery(boolean bakery) {
        this.bakery = bakery;
    }

    public boolean getDeli() {
        return deli;
    }

    public void setDeli(boolean deli) {
        this.deli = deli;
    }

    public boolean getPatisserie() {
        return patisserie;
    }

    public void setPatisserie(boolean patisserie) {
        this.patisserie = patisserie;
    }

    public boolean getCoffeeShop() {
        return coffeeShop;
    }

    public void setCoffeeShop(boolean coffeeShop) {
        this.coffeeShop = coffeeShop;
    }

    public boolean getNewSellingChannel() {
        return newSellingChannel;
    }

    public void setNewSellingChannel(boolean newSellingChannel) {
        this.newSellingChannel = newSellingChannel;
    }

    public boolean getCustomerOrdering() {
        return customerOrdering;
    }

    public void setCustomerOrdering(boolean customerOrdering) {
        this.customerOrdering = customerOrdering;
    }

    public boolean getHotFoodSeating() {
        return hotFoodSeating;
    }

    public void setHotFoodSeating(boolean hotFoodSeating) {
        this.hotFoodSeating = hotFoodSeating;
    }

    public boolean getTillPointSales() {
        return tillPointSales;
    }

    public void setTillPointSales(boolean tillPointSales) {
        this.tillPointSales = tillPointSales;
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        final Facilities facilities = (Facilities) o;

        return new EqualsBuilder()
                .append(bakery, facilities.bakery)
                .append(deli, facilities.deli)
                .append(patisserie, facilities.patisserie)
                .append(coffeeShop, facilities.coffeeShop)
                .append(newSellingChannel, facilities.newSellingChannel)
                .append(customerOrdering, facilities.customerOrdering)
                .append(hotFoodSeating, facilities.hotFoodSeating)
                .append(tillPointSales, facilities.tillPointSales)
                .isEquals();
    }
}