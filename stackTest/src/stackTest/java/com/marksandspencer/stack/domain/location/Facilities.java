package com.marksandspencer.stack.domain.location;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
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

    public void setFoods(Boolean foods) {
        this.foods = foods;
    }

    public Boolean getCH() {
        return cH;
    }

    public void setCH(Boolean cH) {
        this.cH = cH;
    }
}
