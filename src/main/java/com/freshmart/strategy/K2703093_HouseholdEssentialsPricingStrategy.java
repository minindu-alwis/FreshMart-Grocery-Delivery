package com.freshmart.strategy;

import com.freshmart.model.K2703093_Category;

/** Table 1, Household Essentials: delivery LKR 500, minimum LKR 4,000, discount 10%, tax 10%. */
public class K2703093_HouseholdEssentialsPricingStrategy extends K2703093_CategoryPricingStrategy {

    public K2703093_HouseholdEssentialsPricingStrategy() {
        super(K2703093_Category.HOUSEHOLD_ESSENTIALS, "500.00", "4000.00", "0.10", "0.10");
    }
}
