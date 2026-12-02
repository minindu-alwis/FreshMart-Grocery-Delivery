package com.freshmart.decorator;

import com.freshmart.model.E314115_Category;
import com.freshmart.strategy.E314115_PricingStrategy;
import com.freshmart.strategy.E314115_PricingStrategyRegistry;
import com.freshmart.util.E314115_MoneyFormatter;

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
public class E314115_DeliveryFeeDecorator extends E314115_BillDecorator {

    private E314115_Category chargedCategory;

    public E314115_DeliveryFeeDecorator(E314115_Bill wrappedBill, E314115_PricingStrategyRegistry pricingStrategies) {
        super(wrappedBill, pricingStrategies);
    }

    @Override
    protected BigDecimal calculateAdjustment() {
        BigDecimal fee = BigDecimal.ZERO;
        for (E314115_Category category : getOrder().getSubtotalsByCategory().keySet()) {
            E314115_PricingStrategy strategy = pricingStrategies.strategyFor(category);
            if (strategy.getDeliveryFee().compareTo(fee) > 0) {
                fee = strategy.getDeliveryFee();
                chargedCategory = category;
            }
        }
        return E314115_MoneyFormatter.round(fee);
    }

    @Override
    protected E314115_BillStep getStep() {
        return E314115_BillStep.DELIVERY_FEE;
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
                + chargedCategory.getDisplayName() + ": " + E314115_MoneyFormatter.format(getAdjustment()) + ")");
    }
}
