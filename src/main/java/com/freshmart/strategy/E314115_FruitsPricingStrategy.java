package com.freshmart.strategy;

import com.freshmart.model.E314115_Category;

/** Table 1, Fruits: delivery LKR 350, minimum LKR 2,500, discount 5%, tax 5%. */
public class E314115_FruitsPricingStrategy extends E314115_CategoryPricingStrategy {

    public E314115_FruitsPricingStrategy() {
        super(E314115_Category.FRUITS, "350.00", "2500.00", "0.05", "0.05");
    }
}
