package com.freshmart.strategy;

import com.freshmart.model.E314115_Category;

import java.math.BigDecimal;

/**
 * Holds the four values every category strategy has, so each concrete strategy
 * only has to state its own numbers. The values are BigDecimal created from
 * strings, which keeps rates such as 0.05 exact.
 */
public abstract class E314115_CategoryPricingStrategy implements E314115_PricingStrategy {

    private final E314115_Category category;
    private final BigDecimal deliveryFee;
    private final BigDecimal minimumOrderValue;
    private final BigDecimal discountRate;
    private final BigDecimal taxRate;

    protected E314115_CategoryPricingStrategy(E314115_Category category, String deliveryFee,
                                              String minimumOrderValue, String discountRate, String taxRate) {
        this.category = category;
        this.deliveryFee = new BigDecimal(deliveryFee);
        this.minimumOrderValue = new BigDecimal(minimumOrderValue);
        this.discountRate = new BigDecimal(discountRate);
        this.taxRate = new BigDecimal(taxRate);
    }

    @Override
    public E314115_Category getCategory() {
        return category;
    }

    @Override
    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    @Override
    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }

    @Override
    public BigDecimal getDiscountRate() {
        return discountRate;
    }

    @Override
    public BigDecimal getTaxRate() {
        return taxRate;
    }

    @Override
    public String toString() {
        return category.getDisplayName() + " pricing";
    }
}
