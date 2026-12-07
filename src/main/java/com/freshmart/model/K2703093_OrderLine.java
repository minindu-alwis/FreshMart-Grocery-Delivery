package com.freshmart.model;

import java.math.BigDecimal;

/**
 * One product in an order with the quantity bought.
 *
 * The name, category and unit price are copied from the product at the moment
 * the order is placed. If the administrator later changes the price, old
 * invoices still show what the customer actually paid.
 */
public record K2703093_OrderLine(String productId, String productName, K2703093_Category category,
                                BigDecimal unitPrice, int quantity) {

    public K2703093_OrderLine {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be at least 1");
        }
    }

    /** Copies the current details of a catalogue product into a new line. */
    public static K2703093_OrderLine of(K2703093_Product product, int quantity) {
        return new K2703093_OrderLine(product.getProductId(), product.getProductName(),
                product.getCategory(), product.getUnitPrice(), quantity);
    }

    /** Unit Price x Quantity (step 1 of the bill, for this line). */
    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
