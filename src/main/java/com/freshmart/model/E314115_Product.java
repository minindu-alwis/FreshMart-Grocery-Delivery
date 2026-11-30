package com.freshmart.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * One product in the FreshMart catalogue, with the five attributes listed in
 * the case study plus the stock quantity that the administrator maintains.
 */
public class E314115_Product {

    /** At or below this many units a product is shown as Low Stock (assumption A4). */
    public static final int LOW_STOCK_THRESHOLD = 10;

    private final String productId;
    private String productName;
    private E314115_Category category;
    private BigDecimal unitPrice;
    private int stockQuantity;
    private E314115_StockStatus stockStatus;

    public E314115_Product(String productId, String productName, E314115_Category category,
                           BigDecimal unitPrice, int stockQuantity, E314115_StockStatus stockStatus) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
        this.stockStatus = stockStatus;
    }

    /** Only In Stock products can go into a delivery order (order rule 1). */
    public boolean isOrderable() {
        return stockStatus == E314115_StockStatus.IN_STOCK && stockQuantity > 0;
    }

    /** Takes units out of stock when an order is placed and updates the status to match. */
    public void reduceStock(int quantity) {
        if (quantity <= 0 || quantity > stockQuantity) {
            throw new IllegalArgumentException("Cannot take " + quantity + " units of " + productId
                    + " from a stock of " + stockQuantity);
        }
        stockQuantity -= quantity;
        refreshStatusFromQuantity();
    }

    /** Puts units back when an order is cancelled. */
    public void restoreStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to restore must be positive");
        }
        stockQuantity += quantity;
        refreshStatusFromQuantity();
    }

    /** Sets the status that matches the current quantity. */
    public void refreshStatusFromQuantity() {
        stockStatus = E314115_StockStatus.fromQuantity(stockQuantity, LOW_STOCK_THRESHOLD);
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public E314115_Category getCategory() {
        return category;
    }

    public void setCategory(E314115_Category category) {
        this.category = category;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public E314115_StockStatus getStockStatus() {
        return stockStatus;
    }

    public void setStockStatus(E314115_StockStatus stockStatus) {
        this.stockStatus = stockStatus;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof E314115_Product product && productId.equals(product.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId);
    }

    @Override
    public String toString() {
        return productId + " - " + productName;
    }
}
