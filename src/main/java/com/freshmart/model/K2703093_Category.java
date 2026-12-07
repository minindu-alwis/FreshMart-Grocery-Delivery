package com.freshmart.model;

/**
 * The four product categories in the case study. The category only names the
 * group of products; all of its money rules (delivery fee, minimum order value,
 * discount and tax) live in its pricing strategy, so this enum never needs a
 * switch statement on prices.
 */
public enum K2703093_Category {

    VEGETABLES("Vegetables", "VEG"),
    FRUITS("Fruits", "FRU"),
    DAIRY("Dairy", "DAI"),
    HOUSEHOLD_ESSENTIALS("Household Essentials", "HH");

    private final String displayName;
    private final String idPrefix;

    K2703093_Category(String displayName, String idPrefix) {
        this.displayName = displayName;
        this.idPrefix = idPrefix;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** Suggested start of a product ID in this category, e.g. VEG for VEG001. */
    public String getIdPrefix() {
        return idPrefix;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
