package com.freshmart.strategy;

import com.freshmart.model.K2703093_Category;

/** Table 1, Fruits: delivery LKR 350, minimum LKR 2,500, discount 5%, tax 5%. */
public class K2703093_FruitsPricingStrategy extends K2703093_CategoryPricingStrategy {

    public K2703093_FruitsPricingStrategy() {
        super(K2703093_Category.FRUITS, "350.00", "2500.00", "0.05", "0.05");
    }
}
