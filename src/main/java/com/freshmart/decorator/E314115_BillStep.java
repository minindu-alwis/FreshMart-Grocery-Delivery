package com.freshmart.decorator;

/** The steps of the final bill calculation, in the order the case study gives. */
public enum E314115_BillStep {

    PRODUCT_TOTAL("Product total"),
    DISCOUNT("Discount"),
    DELIVERY_FEE("Delivery fee"),
    TAX("Tax");

    private final String displayName;

    E314115_BillStep(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
