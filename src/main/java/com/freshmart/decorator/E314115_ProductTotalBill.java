package com.freshmart.decorator;

import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderLine;
import com.freshmart.util.E314115_MoneyFormatter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Decorator pattern: the concrete component, i.e. the innermost layer.
 * Step 1 of the bill: product total = sum of (Unit Price x Quantity).
 */
public class E314115_ProductTotalBill implements E314115_Bill {

    private final E314115_Order order;

    public E314115_ProductTotalBill(E314115_Order order) {
        this.order = order;
    }

    @Override
    public E314115_Order getOrder() {
        return order;
    }

    @Override
    public BigDecimal getAmount() {
        return E314115_MoneyFormatter.round(order.getProductTotal());
    }

    @Override
    public List<E314115_BillLine> getLines() {
        List<String> details = new ArrayList<>();
        for (E314115_OrderLine line : order.getLines()) {
            details.add(line.productName() + ": " + E314115_MoneyFormatter.format(line.unitPrice())
                    + " x " + line.quantity() + " = " + E314115_MoneyFormatter.format(line.lineTotal()));
        }
        List<E314115_BillLine> lines = new ArrayList<>();
        lines.add(new E314115_BillLine(E314115_BillStep.PRODUCT_TOTAL, "Product total",
                getAmount(), getAmount(), details));
        return lines;
    }

    /** No discount has been applied at the base layer. */
    @Override
    public BigDecimal getDiscountFor(E314115_Category category) {
        return BigDecimal.ZERO;
    }
}
