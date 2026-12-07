package com.freshmart.decorator;

import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderLine;
import com.freshmart.util.K2703093_MoneyFormatter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Decorator pattern: the concrete component, i.e. the innermost layer.
 * Step 1 of the bill: product total = sum of (Unit Price x Quantity).
 */
public class K2703093_ProductTotalBill implements K2703093_Bill {

    private final K2703093_Order order;

    public K2703093_ProductTotalBill(K2703093_Order order) {
        this.order = order;
    }

    @Override
    public K2703093_Order getOrder() {
        return order;
    }

    @Override
    public BigDecimal getAmount() {
        return K2703093_MoneyFormatter.round(order.getProductTotal());
    }

    @Override
    public List<K2703093_BillLine> getLines() {
        List<String> details = new ArrayList<>();
        for (K2703093_OrderLine line : order.getLines()) {
            details.add(line.productName() + ": " + K2703093_MoneyFormatter.format(line.unitPrice())
                    + " x " + line.quantity() + " = " + K2703093_MoneyFormatter.format(line.lineTotal()));
        }
        List<K2703093_BillLine> lines = new ArrayList<>();
        lines.add(new K2703093_BillLine(K2703093_BillStep.PRODUCT_TOTAL, "Product total",
                getAmount(), getAmount(), details));
        return lines;
    }

    /** No discount has been applied at the base layer. */
    @Override
    public BigDecimal getDiscountFor(K2703093_Category category) {
        return BigDecimal.ZERO;
    }
}
