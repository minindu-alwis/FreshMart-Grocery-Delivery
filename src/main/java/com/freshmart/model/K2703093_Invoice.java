package com.freshmart.model;

import com.freshmart.decorator.K2703093_Bill;
import com.freshmart.decorator.K2703093_BillLine;
import com.freshmart.decorator.K2703093_BillStep;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * A detailed invoice for one order. It reads every figure from the layered
 * bill (Decorator pattern), so the invoice never recalculates anything itself
 * and can never disagree with the bill.
 */
public class K2703093_Invoice {

    private final String invoiceNumber;
    private final K2703093_Order order;
    private final K2703093_Bill bill;
    private final LocalDateTime issuedAt;

    public K2703093_Invoice(String invoiceNumber, K2703093_Order order, K2703093_Bill bill, LocalDateTime issuedAt) {
        this.invoiceNumber = invoiceNumber;
        this.order = order;
        this.bill = bill;
        this.issuedAt = issuedAt;
    }

    /** Finds the line for one calculation step. */
    public K2703093_BillLine lineFor(K2703093_BillStep step) {
        for (K2703093_BillLine line : bill.getLines()) {
            if (line.step() == step) {
                return line;
            }
        }
        throw new IllegalStateException("The bill has no " + step + " step");
    }

    public BigDecimal getProductTotal() {
        return lineFor(K2703093_BillStep.PRODUCT_TOTAL).amount();
    }

    /** Shown as a positive number on the invoice, e.g. "Discount: LKR 700.00". */
    public BigDecimal getDiscountTotal() {
        return lineFor(K2703093_BillStep.DISCOUNT).amount().negate();
    }

    public BigDecimal getDeliveryFee() {
        return lineFor(K2703093_BillStep.DELIVERY_FEE).amount();
    }

    public BigDecimal getTaxTotal() {
        return lineFor(K2703093_BillStep.TAX).amount();
    }

    /** Step 5: the final payable amount, read from the outermost layer of the bill. */
    public BigDecimal getFinalAmount() {
        return bill.getAmount();
    }

    public List<K2703093_BillLine> getBillLines() {
        return bill.getLines();
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public K2703093_Order getOrder() {
        return order;
    }

    public K2703093_Customer getCustomer() {
        return order.getCustomer();
    }

    public K2703093_Bill getBill() {
        return bill;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public boolean isCancelled() {
        return order.getStatus() == K2703093_OrderStatus.CANCELLED;
    }
}
