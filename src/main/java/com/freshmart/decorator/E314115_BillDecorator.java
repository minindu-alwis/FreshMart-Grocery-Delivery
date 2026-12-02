package com.freshmart.decorator;

import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Order;
import com.freshmart.strategy.E314115_PricingStrategyRegistry;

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
public abstract class E314115_BillDecorator implements E314115_Bill {

    protected final E314115_Bill wrappedBill;
    protected final E314115_PricingStrategyRegistry pricingStrategies;

    private BigDecimal cachedAdjustment;

    protected E314115_BillDecorator(E314115_Bill wrappedBill, E314115_PricingStrategyRegistry pricingStrategies) {
        this.wrappedBill = wrappedBill;
        this.pricingStrategies = pricingStrategies;
    }

    /** What this layer adds to the bill (negative for a discount). */
    protected abstract BigDecimal calculateAdjustment();

    protected abstract E314115_BillStep getStep();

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
    public E314115_Order getOrder() {
        return wrappedBill.getOrder();
    }

    @Override
    public BigDecimal getAmount() {
        return wrappedBill.getAmount().add(getAdjustment());
    }

    @Override
    public List<E314115_BillLine> getLines() {
        List<E314115_BillLine> lines = new ArrayList<>(wrappedBill.getLines());
        lines.add(new E314115_BillLine(getStep(), getDescription(), getAdjustment(), getAmount(), getDetails()));
        return lines;
    }

    @Override
    public BigDecimal getDiscountFor(E314115_Category category) {
        return wrappedBill.getDiscountFor(category);
    }
}
