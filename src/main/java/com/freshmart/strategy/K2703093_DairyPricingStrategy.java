package com.freshmart.strategy;

import com.freshmart.model.K2703093_Category;

/** Table 1, Dairy: delivery LKR 400, minimum LKR 3,000, discount 8%, tax 8%. */
public class K2703093_DairyPricingStrategy extends K2703093_CategoryPricingStrategy {

    public K2703093_DairyPricingStrategy() {
        super(K2703093_Category.DAIRY, "400.00", "3000.00", "0.08", "0.08");
    }
}
