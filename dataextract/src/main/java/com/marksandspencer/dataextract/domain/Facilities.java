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
    private Boolean bakery;

    @JsonProperty
    private Boolean deli;

    @JsonProperty
    private Boolean patisserie;

    @JsonProperty
    private Boolean coffeeShop;

    @JsonProperty
    private Boolean newSellingChannel;

    @JsonProperty
    private Boolean customerOrdering;

    @JsonProperty
    private Boolean hotFoodSeating;

    @JsonProperty
    private Boolean tillPointSales;

    @JsonProperty
    private Boolean foods;

    @JsonProperty
    private Boolean cH;

    public Boolean getBakery() {
        return bakery;
    }

    public void setBakery(Boolean bakery) {
        this.bakery = bakery;
    }

    public Boolean getDeli() {
        return deli;
    }

    public void setDeli(Boolean deli) {
        this.deli = deli;
    }

    public Boolean getPatisserie() {
        return patisserie;
    }

    public void setPatisserie(Boolean patisserie) {
        this.patisserie = patisserie;
    }

    public Boolean getCoffeeShop() {
        return coffeeShop;
    }

    public void setCoffeeShop(Boolean coffeeShop) {
        this.coffeeShop = coffeeShop;
    }

    public Boolean getNewSellingChannel() {
        return newSellingChannel;
    }

    public void setNewSellingChannel(Boolean newSellingChannel) {
        this.newSellingChannel = newSellingChannel;
    }

    public Boolean getCustomerOrdering() {
        return customerOrdering;
    }

    public void setCustomerOrdering(Boolean customerOrdering) {
        this.customerOrdering = customerOrdering;
    }

    public Boolean getHotFoodSeating() {
        return hotFoodSeating;
    }

    public void setHotFoodSeating(Boolean hotFoodSeating) {
        this.hotFoodSeating = hotFoodSeating;
    }

    public Boolean getTillPointSales() {
        return tillPointSales;
    }

    public void setTillPointSales(Boolean tillPointSales) {
        this.tillPointSales = tillPointSales;
    }

    public Boolean getFoods() {
        return foods;
    }

    public void setFoods(final Boolean foods) {
        this.foods = foods;
    }


    public Boolean getcH() {
        return cH;
    }

    public void setcH(Boolean cH) {
        this.cH = cH;
    }



    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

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