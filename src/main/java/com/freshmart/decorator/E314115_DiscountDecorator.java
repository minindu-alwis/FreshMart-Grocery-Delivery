package com.freshmart.decorator;

import com.freshmart.model.E314115_Category;
import com.freshmart.strategy.E314115_PricingStrategy;
import com.freshmart.strategy.E314115_PricingStrategyRegistry;
import com.freshmart.util.E314115_MoneyFormatter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Step 2 of the bill: the category-specific discount.
 *
 * Case-study rule: customers whose order value exceeds LKR 10,000 receive the
 * category-specific discount on the total product value before tax. "Exceeds"
 * means strictly more than 10,000, so an order of exactly LKR 10,000.00 gets no
 * discount. Each category's share of the products gets its own category's rate.
 */
public class E314115_DiscountDecorator extends E314115_BillDecorator {

    public static final BigDecimal DISCOUNT_THRESHOLD = new BigDecimal("10000.00");

    private Map<E314115_Category, BigDecimal> discountsByCategory;

    public E314115_DiscountDecorator(E314115_Bill wrappedBill, E314115_PricingStrategyRegistry pricingStrategies) {
        super(wrappedBill, pricingStrategies);
    }

    /** True when the product total is strictly greater than LKR 10,000. */
    public boolean isEligible() {
        return getOrder().getProductTotal().compareTo(DISCOUNT_THRESHOLD) > 0;
    }

    private Map<E314115_Category, BigDecimal> discounts() {
        if (discountsByCategory == null) {
            discountsByCategory = new EnumMap<>(E314115_Category.class);
            if (isEligible()) {
                for (Map.Entry<E314115_Category, BigDecimal> entry : getOrder().getSubtotalsByCategory().entrySet()) {
                    E314115_PricingStrategy strategy = pricingStrategies.strategyFor(entry.getKey());
                    discountsByCategory.put(entry.getKey(), strategy.calculateDiscount(entry.getValue()));
                }
            }
        }
        return discountsByCategory;
    }

    @Override
    protected BigDecimal calculateAdjustment() {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal discount : discounts().values()) {
            total = total.add(discount);
        }
        // a discount lowers the bill; rounding also gives "0.00" rather than "0" when
        // there is no discount, so every amount on the bill has two decimals (defect D1)
        return E314115_MoneyFormatter.round(total.negate());
    }

    @Override
    public BigDecimal getDiscountFor(E314115_Category category) {
        return discounts().getOrDefault(category, BigDecimal.ZERO);
    }

    @Override
    protected E314115_BillStep getStep() {
        return E314115_BillStep.DISCOUNT;
    }

    @Override
    protected String getDescription() {
        return isEligible() ? "Discount (order value above LKR 10,000)"
                : "Discount (not eligible - order value is not above LKR 10,000)";
    }

    @Override
    protected List<String> getDetails() {
        List<String> details = new ArrayList<>();
        Map<E314115_Category, BigDecimal> subtotals = getOrder().getSubtotalsByCategory();
        for (Map.Entry<E314115_Category, BigDecimal> entry : discounts().entrySet()) {
            E314115_PricingStrategy strategy = pricingStrategies.strategyFor(entry.getKey());
            details.add(entry.getKey().getDisplayName() + ": " + E314115_MoneyFormatter.percent(strategy.getDiscountRate())
                    + " of " + E314115_MoneyFormatter.format(subtotals.get(entry.getKey()))
                    + " = " + E314115_MoneyFormatter.format(entry.getValue()));
        }
        return details;
    }
}
