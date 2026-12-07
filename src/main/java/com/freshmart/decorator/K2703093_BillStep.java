package com.freshmart.decorator;

/** The steps of the final bill calculation, in the order the case study gives. */
public enum K2703093_BillStep {

    PRODUCT_TOTAL("Product total"),
    DISCOUNT("Discount"),
    DELIVERY_FEE("Delivery fee"),
    TAX("Tax");

    private final String displayName;

    K2703093_BillStep(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
