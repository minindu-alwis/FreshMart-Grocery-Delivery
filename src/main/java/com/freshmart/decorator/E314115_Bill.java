package com.freshmart.decorator;

import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Order;

import java.math.BigDecimal;
import java.util.List;

/**
 * Decorator pattern: the component interface.
 *
 * A bill starts as the plain product total and is then wrapped, one layer at a
 * time, by the discount, delivery fee and tax decorators. Every layer is itself
 * a Bill, so the next layer cannot tell whether it wraps the base bill or
 * another decorator.
 */
public interface E314115_Bill {

    /** The order this bill is for. */
    E314115_Order getOrder();

    /** Running total after this layer (the final payable amount at the outer layer). */
    BigDecimal getAmount();

    /** One line per calculation step so far, in the order they were applied. */
    List<E314115_BillLine> getLines();

    /**
     * Discount taken off one category so far. The tax layer needs this because
     * tax is charged on the discounted product value of each category.
     */
    BigDecimal getDiscountFor(E314115_Category category);
}
