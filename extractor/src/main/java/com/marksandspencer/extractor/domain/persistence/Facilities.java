package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Facilities {

    private Boolean bakery;

    private Boolean deli;

    private Boolean patisserie;

    private Boolean coffeeShop;

    private Boolean newSellingChannel;

    private Boolean customerOrdering;

    private Boolean hotFoodSeating;

    private Boolean tillPointSales;

    private Boolean foods;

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
