package com.marksandspencer.dataextract.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
        "bakery",
        "deli",
        "patisserie",
        "coffeeShop",
        "newSellingChannel",
        "customerOrdering",
        "hotFoodSeating",
        "tillPointSales",
        "foods",
        "cH"
        })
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

    @JsonProperty
    private boolean foods;

    @JsonProperty
    private boolean cH;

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

    public boolean getFoods() {
        return foods;
    }

    public void setFoods(final boolean foods) {
        this.foods = foods;
    }

    public boolean getCH() {
        return cH;
    }

    public void setCH(final boolean cH) {
        this.cH = cH;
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
                .append(foods, facilities.foods)
                .append(cH, facilities.cH)
                .isEquals();
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Facilities{");
        sb.append("bakery=").append(bakery);
        sb.append(", deli=").append(deli);
        sb.append(", patisserie=").append(patisserie);
        sb.append(", coffeeShop=").append(coffeeShop);
        sb.append(", newSellingChannel=").append(newSellingChannel);
        sb.append(", customerOrdering=").append(customerOrdering);
        sb.append(", hotFoodSeating=").append(hotFoodSeating);
        sb.append(", tillPointSales=").append(tillPointSales);
        sb.append(", foods=").append(foods);
        sb.append(", cH=").append(cH);
        sb.append('}');
        return sb.toString();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(bakery)
                .append(deli)
                .append(patisserie)
                .append(coffeeShop)
                .append(newSellingChannel)
                .append(customerOrdering)
                .append(hotFoodSeating)
                .append(tillPointSales)
                .append(foods)
                .append(cH)
                .toHashCode();
    }
}