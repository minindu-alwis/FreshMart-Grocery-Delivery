package com.freshmart.strategy;

import com.freshmart.model.E314115_Category;

/** Table 1, Household Essentials: delivery LKR 500, minimum LKR 4,000, discount 10%, tax 10%. */
public class E314115_HouseholdEssentialsPricingStrategy extends E314115_CategoryPricingStrategy {

    public E314115_HouseholdEssentialsPricingStrategy() {
        super(E314115_Category.HOUSEHOLD_ESSENTIALS, "500.00", "4000.00", "0.10", "0.10");
    }
}
