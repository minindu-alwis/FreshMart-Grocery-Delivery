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
 * Step 4 of the bill: tax according to the product categories.
 *
 * Each category is taxed at its own rate on its product value after that
 * category's discount. The delivery fee is a service charge, not a product,
 * so it has no category and is not taxed (assumption A5).
 */
public class E314115_TaxDecorator extends E314115_BillDecorator {

    private Map<E314115_Category, BigDecimal> taxByCategory;
    private Map<E314115_Category, BigDecimal> taxableByCategory;

    public E314115_TaxDecorator(E314115_Bill wrappedBill, E314115_PricingStrategyRegistry pricingStrategies) {
        super(wrappedBill, pricingStrategies);
    }

    private Map<E314115_Category, BigDecimal> taxes() {
        if (taxByCategory == null) {
            taxByCategory = new EnumMap<>(E314115_Category.class);
            taxableByCategory = new EnumMap<>(E314115_Category.class);
            for (Map.Entry<E314115_Category, BigDecimal> entry : getOrder().getSubtotalsByCategory().entrySet()) {
                E314115_Category category = entry.getKey();
                // the discount comes from the inner layers through the Bill interface
                BigDecimal taxable = entry.getValue().subtract(wrappedBill.getDiscountFor(category));
                E314115_PricingStrategy strategy = pricingStrategies.strategyFor(category);
                taxableByCategory.put(category, taxable);
                taxByCategory.put(category, strategy.calculateTax(taxable));
            }
        }
        return taxByCategory;
    }

    @Override
    protected BigDecimal calculateAdjustment() {
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal tax : taxes().values()) {
            total = total.add(tax);
        }
        return total;
    }

    @Override
    protected E314115_BillStep getStep() {
        return E314115_BillStep.TAX;
    }

    @Override
    protected String getDescription() {
        return "Tax (by product category)";
    }

    @Override
    protected List<String> getDetails() {
        List<String> details = new ArrayList<>();
        for (Map.Entry<E314115_Category, BigDecimal> entry : taxes().entrySet()) {
            E314115_PricingStrategy strategy = pricingStrategies.strategyFor(entry.getKey());
            details.add(entry.getKey().getDisplayName() + ": " + E314115_MoneyFormatter.percent(strategy.getTaxRate())
                    + " of " + E314115_MoneyFormatter.format(taxableByCategory.get(entry.getKey()))
                    + " = " + E314115_MoneyFormatter.format(entry.getValue()));
        }
        return details;
    }
}
