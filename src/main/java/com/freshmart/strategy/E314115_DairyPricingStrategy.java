package com.freshmart.strategy;

import com.freshmart.model.E314115_Category;

/** Table 1, Dairy: delivery LKR 400, minimum LKR 3,000, discount 8%, tax 8%. */
public class E314115_DairyPricingStrategy extends E314115_CategoryPricingStrategy {

    public E314115_DairyPricingStrategy() {
        super(E314115_Category.DAIRY, "400.00", "3000.00", "0.08", "0.08");
    }
}
