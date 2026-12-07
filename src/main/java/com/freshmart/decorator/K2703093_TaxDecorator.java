package com.freshmart.decorator;

import com.freshmart.model.K2703093_Category;
import com.freshmart.strategy.K2703093_PricingStrategy;
import com.freshmart.strategy.K2703093_PricingStrategyRegistry;
import com.freshmart.util.K2703093_MoneyFormatter;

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
public class K2703093_TaxDecorator extends K2703093_BillDecorator {

    private Map<K2703093_Category, BigDecimal> taxByCategory;
    private Map<K2703093_Category, BigDecimal> taxableByCategory;

    public K2703093_TaxDecorator(K2703093_Bill wrappedBill, K2703093_PricingStrategyRegistry pricingStrategies) {
        super(wrappedBill, pricingStrategies);
    }

    private Map<K2703093_Category, BigDecimal> taxes() {
        if (taxByCategory == null) {
            taxByCategory = new EnumMap<>(K2703093_Category.class);
            taxableByCategory = new EnumMap<>(K2703093_Category.class);
            for (Map.Entry<K2703093_Category, BigDecimal> entry : getOrder().getSubtotalsByCategory().entrySet()) {
                K2703093_Category category = entry.getKey();
                // the discount comes from the inner layers through the Bill interface
                BigDecimal taxable = entry.getValue().subtract(wrappedBill.getDiscountFor(category));
                K2703093_PricingStrategy strategy = pricingStrategies.strategyFor(category);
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
    protected K2703093_BillStep getStep() {
        return K2703093_BillStep.TAX;
    }

    @Override
    protected String getDescription() {
        return "Tax (by product category)";
    }

    @Override
    protected List<String> getDetails() {
        List<String> details = new ArrayList<>();
        for (Map.Entry<K2703093_Category, BigDecimal> entry : taxes().entrySet()) {
            K2703093_PricingStrategy strategy = pricingStrategies.strategyFor(entry.getKey());
            details.add(entry.getKey().getDisplayName() + ": " + K2703093_MoneyFormatter.percent(strategy.getTaxRate())
                    + " of " + K2703093_MoneyFormatter.format(taxableByCategory.get(entry.getKey()))
                    + " = " + K2703093_MoneyFormatter.format(entry.getValue()));
        }
        return details;
    }
}
