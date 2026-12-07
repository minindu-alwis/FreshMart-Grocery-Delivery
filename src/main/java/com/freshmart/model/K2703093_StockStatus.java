package com.freshmart.model;

/** Stock status of a product, exactly as named in the case study. */
public enum K2703093_StockStatus {

    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock");

    private final String displayName;

    K2703093_StockStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Works out the status that matches a quantity: nothing left is Out of
     * Stock, at or below the threshold is Low Stock, anything above is In Stock.
     */
    public static K2703093_StockStatus fromQuantity(int quantity, int lowStockThreshold) {
        if (quantity <= 0) {
            return OUT_OF_STOCK;
        }
        return quantity <= lowStockThreshold ? LOW_STOCK : IN_STOCK;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
