package com.freshmart.strategy;

import com.freshmart.model.K2703093_Category;

/** Table 1, Vegetables: delivery LKR 300, minimum LKR 2,000, discount 5%, tax 5%. */
public class K2703093_VegetablesPricingStrategy extends K2703093_CategoryPricingStrategy {

    public K2703093_VegetablesPricingStrategy() {
        super(K2703093_Category.VEGETABLES, "300.00", "2000.00", "0.05", "0.05");
    }
}
