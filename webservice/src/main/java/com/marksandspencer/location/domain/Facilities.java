package com.marksandspencer.location.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(description = "If true then the location has a bakery. Mapped if any site/ArticleGroup object in I0005 contains DeptNo = ZF01")
    private Boolean bakery;

    @JsonProperty
    @Schema(description = "If true then the location has a Deli. Mapped if any site/ArticleGroup object in I0005 contains DeptNo = ZF02")
    private Boolean deli;

    @JsonProperty
    @Schema(description = "If true then the location has a Patisserie. Mapped if any site/ArticleGroup object in I0005 contains DeptNo = ZF03")
    private Boolean patisserie;

    @JsonProperty
    @Schema(description = "If true then the location has a Coffee Shop. Mapped if any site/ArticleGroup object in I0005 contains DeptNo = ZF04")
    private Boolean coffeeShop;

    @JsonProperty
    @Schema(description = "If true then the location has a Coffee Shop. Mapped if any site/ArticleGroup object in I0005 contains DeptNo = ZF05")
    private Boolean newSellingChannel;

    @JsonProperty
    @Schema(description = "If true then the location has a Customer Ordering. Mapped if any site/ArticleGroup object in I0005 contains DeptNo = ZF06")
    private Boolean customerOrdering;

    @JsonProperty
    @Schema(description = "If true then the location has a Hot Food Seating. Mapped if any site/ArticleGroup object in I0005 contains DeptNo = ZF07")
    private Boolean hotFoodSeating;

    @JsonProperty
    @Schema(description = "If true then the location has a Till Point Scales. Mapped if any site/ArticleGroup object in I0005 contains DeptNo = ZF08")
    private Boolean tillPointSales;

    @JsonProperty
    @Schema(description = "Defines if the site processes or sells foods. Mapped from I005/site/customer if one of the customer segments has DeptNo=ZSIT and Role=Z2 set to Y. True = processes/sells foods")
    private Boolean foods;

    @JsonProperty
    @Schema(description = "Defines if the site processes or sells clothing  and Home goods, If i0005/site//LocationTypeId = 0001, 0003, 0005, 0006, 0007, 0008, 0009, 0010, 0011, 0012, 0013, 0014, 0015, 0016, 0017, 0020 then true. True = processes/sells Clothing & Home")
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