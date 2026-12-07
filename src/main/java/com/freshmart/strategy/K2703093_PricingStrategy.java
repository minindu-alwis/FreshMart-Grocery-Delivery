package com.freshmart.strategy;

import com.freshmart.model.K2703093_Category;
import com.freshmart.util.K2703093_MoneyFormatter;

import java.math.BigDecimal;

/**
 * Strategy pattern: the money rules of one product category (one row of
 * Table 1 in the case study).
 *
 * The billing code (the bill decorators) only ever talks to this interface. It
 * asks "what is your discount on this amount?" or "what is your tax?" without
 * knowing which category it is dealing with, so a new category or a changed
 * rate never needs a change to the billing code.
 */
public interface K2703093_PricingStrategy {

    K2703093_Category getCategory();

    BigDecimal getDeliveryFee();

    BigDecimal getMinimumOrderValue();

    BigDecimal getDiscountRate();

    BigDecimal getTaxRate();

    /** Category discount on the product value of this category, rounded to cents. */
    default BigDecimal calculateDiscount(BigDecimal categorySubtotal) {
        return K2703093_MoneyFormatter.round(categorySubtotal.multiply(getDiscountRate()));
    }

    /** Category tax on the (already discounted) product value of this category. */
    default BigDecimal calculateTax(BigDecimal taxableAmount) {
        return K2703093_MoneyFormatter.round(taxableAmount.multiply(getTaxRate()));
    }
}
