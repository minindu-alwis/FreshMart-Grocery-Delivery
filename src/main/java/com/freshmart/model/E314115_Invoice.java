package com.freshmart.model;

import com.freshmart.decorator.E314115_Bill;
import com.freshmart.decorator.E314115_BillLine;
import com.freshmart.decorator.E314115_BillStep;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * A detailed invoice for one order. It reads every figure from the layered
 * bill (Decorator pattern), so the invoice never recalculates anything itself
 * and can never disagree with the bill.
 */
public class E314115_Invoice {

    private final String invoiceNumber;
    private final E314115_Order order;
    private final E314115_Bill bill;
    private final LocalDateTime issuedAt;

    public E314115_Invoice(String invoiceNumber, E314115_Order order, E314115_Bill bill, LocalDateTime issuedAt) {
        this.invoiceNumber = invoiceNumber;
        this.order = order;
        this.bill = bill;
        this.issuedAt = issuedAt;
    }

    /** Finds the line for one calculation step. */
    public E314115_BillLine lineFor(E314115_BillStep step) {
        for (E314115_BillLine line : bill.getLines()) {
            if (line.step() == step) {
                return line;
            }
        }
        throw new IllegalStateException("The bill has no " + step + " step");
    }

    public BigDecimal getProductTotal() {
        return lineFor(E314115_BillStep.PRODUCT_TOTAL).amount();
    }

    /** Shown as a positive number on the invoice, e.g. "Discount: LKR 700.00". */
    public BigDecimal getDiscountTotal() {
        return lineFor(E314115_BillStep.DISCOUNT).amount().negate();
    }

    public BigDecimal getDeliveryFee() {
        return lineFor(E314115_BillStep.DELIVERY_FEE).amount();
    }

    public BigDecimal getTaxTotal() {
        return lineFor(E314115_BillStep.TAX).amount();
    }

    /** Step 5: the final payable amount, read from the outermost layer of the bill. */
    public BigDecimal getFinalAmount() {
        return bill.getAmount();
    }

    public List<E314115_BillLine> getBillLines() {
        return bill.getLines();
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public E314115_Order getOrder() {
        return order;
    }

    public E314115_Customer getCustomer() {
        return order.getCustomer();
    }

    public E314115_Bill getBill() {
        return bill;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public boolean isCancelled() {
        return order.getStatus() == E314115_OrderStatus.CANCELLED;
    }
}
