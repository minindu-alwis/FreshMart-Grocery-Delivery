package com.freshmart.strategy;

import com.freshmart.model.E314115_Category;

/** Table 1, Vegetables: delivery LKR 300, minimum LKR 2,000, discount 5%, tax 5%. */
public class E314115_VegetablesPricingStrategy extends E314115_CategoryPricingStrategy {

    public E314115_VegetablesPricingStrategy() {
        super(E314115_Category.VEGETABLES, "300.00", "2000.00", "0.05", "0.05");
    }
}
