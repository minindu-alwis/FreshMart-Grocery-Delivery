package com.freshmart.decorator;

import com.freshmart.model.K2703093_Category;
import com.freshmart.strategy.K2703093_PricingStrategy;
import com.freshmart.strategy.K2703093_PricingStrategyRegistry;
import com.freshmart.util.K2703093_MoneyFormatter;

import java.math.BigDecimal;
import java.util.List;

/**
 * Step 3 of the bill: the delivery fee.
 *
 * An order is one delivery to one address in one time slot, so one fee is
 * charged: the highest delivery fee among the categories in the order
 * (assumption A3). An order of vegetables only pays LKR 300; add a household
 * item and the order pays LKR 500.
 */
public class K2703093_DeliveryFeeDecorator extends K2703093_BillDecorator {

    private K2703093_Category chargedCategory;

    public K2703093_DeliveryFeeDecorator(K2703093_Bill wrappedBill, K2703093_PricingStrategyRegistry pricingStrategies) {
        super(wrappedBill, pricingStrategies);
    }

    @Override
    protected BigDecimal calculateAdjustment() {
        BigDecimal fee = BigDecimal.ZERO;
        for (K2703093_Category category : getOrder().getSubtotalsByCategory().keySet()) {
            K2703093_PricingStrategy strategy = pricingStrategies.strategyFor(category);
            if (strategy.getDeliveryFee().compareTo(fee) > 0) {
                fee = strategy.getDeliveryFee();
                chargedCategory = category;
            }
        }
        return K2703093_MoneyFormatter.round(fee);
    }

    @Override
    protected K2703093_BillStep getStep() {
        return K2703093_BillStep.DELIVERY_FEE;
    }

    @Override
    protected String getDescription() {
        return "Delivery fee";
    }

    @Override
    protected List<String> getDetails() {
        getAdjustment(); // makes sure chargedCategory has been worked out
        if (chargedCategory == null) {
            return List.of();
        }
        return List.of("One delivery per order, charged at the highest category fee ("
                + chargedCategory.getDisplayName() + ": " + K2703093_MoneyFormatter.format(getAdjustment()) + ")");
    }
}
