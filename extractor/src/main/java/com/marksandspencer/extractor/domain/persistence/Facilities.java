package com.marksandspencer.extractor.domain.persistence;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class Facilities {

    private boolean bakery;

    private boolean deli;

    private boolean patisserie;

    private boolean coffeeShop;

    private boolean newSellingChannel;

    private boolean customerOrdering;

    private boolean hotFoodSeating;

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
}
