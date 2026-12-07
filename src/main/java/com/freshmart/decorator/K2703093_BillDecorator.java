package com.freshmart.decorator;

import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Order;
import com.freshmart.strategy.K2703093_PricingStrategyRegistry;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Decorator pattern: the abstract decorator.
 *
 * It wraps another Bill, passes every question on to it, and adds its own
 * adjustment on top. Subclasses only say what their step adds and how to
 * describe it. The rates come from the pricing strategies (Strategy pattern),
 * so the decorators contain no category-specific numbers.
 */
public abstract class K2703093_BillDecorator implements K2703093_Bill {

    protected final K2703093_Bill wrappedBill;
    protected final K2703093_PricingStrategyRegistry pricingStrategies;

    private BigDecimal cachedAdjustment;

    protected K2703093_BillDecorator(K2703093_Bill wrappedBill, K2703093_PricingStrategyRegistry pricingStrategies) {
        this.wrappedBill = wrappedBill;
        this.pricingStrategies = pricingStrategies;
    }

    /** What this layer adds to the bill (negative for a discount). */
    protected abstract BigDecimal calculateAdjustment();

    protected abstract K2703093_BillStep getStep();

    protected abstract String getDescription();

    /** Per-category workings shown under this step on the invoice. */
    protected abstract List<String> getDetails();

    /** The order lines never change, so the adjustment is worked out once and reused. */
    protected final BigDecimal getAdjustment() {
        if (cachedAdjustment == null) {
            cachedAdjustment = calculateAdjustment();
        }
        return cachedAdjustment;
    }

    @Override
    public K2703093_Order getOrder() {
        return wrappedBill.getOrder();
    }

    @Override
    public BigDecimal getAmount() {
        return wrappedBill.getAmount().add(getAdjustment());
    }

    @Override
    public List<K2703093_BillLine> getLines() {
        List<K2703093_BillLine> lines = new ArrayList<>(wrappedBill.getLines());
        lines.add(new K2703093_BillLine(getStep(), getDescription(), getAdjustment(), getAmount(), getDetails()));
        return lines;
    }

    @Override
    public BigDecimal getDiscountFor(K2703093_Category category) {
        return wrappedBill.getDiscountFor(category);
    }
}
