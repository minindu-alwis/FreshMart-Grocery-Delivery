package com.freshmart.builder;

import com.freshmart.exception.E314115_OrderValidationException;
import com.freshmart.exception.E314115_ValidationException;
import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Customer;
import com.freshmart.model.E314115_DeliveryTimeSlot;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderStatus;
import com.freshmart.model.E314115_Product;
import com.freshmart.model.E314115_StockStatus;
import com.freshmart.service.E314115_TestClock;
import com.freshmart.strategy.E314115_PricingStrategyRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Builder pattern: the order rules are checked before an order can exist. */
class E314115_OrderBuilderTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    private E314115_OrderBuilder builder;
    private E314115_Customer customer;
    private E314115_Product carrots;   // 480.00, In Stock
    private E314115_Product milk;      // 520.00, In Stock

    @BeforeEach
    void setUp() {
        E314115_TestClock clock = new E314115_TestClock(TODAY.atTime(10, 0));
        builder = new E314115_OrderBuilder(clock, E314115_PricingStrategyRegistry.createDefault());
        customer = new E314115_Customer("200012345678", "Nimal Perera", "0771234567",
                "No. 25, Flower Road, Colombo 07", "nimal@gmail.com", "hash", TODAY);
        carrots = product("VEG001", E314115_Category.VEGETABLES, "480.00", 100, E314115_StockStatus.IN_STOCK);
        milk = product("DAI001", E314115_Category.DAIRY, "520.00", 100, E314115_StockStatus.IN_STOCK);
    }

    private static E314115_Product product(String id, E314115_Category category, String price, int qty,
                                           E314115_StockStatus status) {
        return new E314115_Product(id, id + " name", category, new BigDecimal(price), qty, status);
    }

    private E314115_OrderBuilder validOrder() {
        return builder.withOrderId("ORD00001").forCustomer(customer)
                .addProduct(carrots, 5) // 2,400.00 >= vegetables minimum 2,000
                .deliverOn(TODAY.plusDays(1)).inTimeSlot(E314115_DeliveryTimeSlot.MORNING);
    }

    @Test
    @DisplayName("A complete, valid order is built in the Placed state")
    void buildsValidOrder() {
        E314115_Order order = validOrder().build();
        assertEquals("ORD00001", order.getOrderId());
        assertEquals(E314115_OrderStatus.PLACED, order.getStatus());
        assertEquals(1, order.getLines().size());
        assertEquals(new BigDecimal("2400.00"), order.getProductTotal());
        assertEquals(E314115_DeliveryTimeSlot.MORNING, order.getTimeSlot());
    }

    @Test
    void emptyOrderIsRefused() {
        builder.withOrderId("ORD00001").forCustomer(customer).deliverOn(TODAY.plusDays(1))
                .inTimeSlot(E314115_DeliveryTimeSlot.MORNING);
        E314115_OrderValidationException e = assertThrows(E314115_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().contains("The order must contain at least one product."));
    }

    @Test
    void outOfStockProductIsRefused() {
        E314115_Product onions = product("VEG005", E314115_Category.VEGETABLES, "720.00", 0, E314115_StockStatus.OUT_OF_STOCK);
        validOrder().addProduct(onions, 1);
        E314115_OrderValidationException e = assertThrows(E314115_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().get(0).contains("Out of Stock"));
    }

    @Test
    @DisplayName("Low Stock is not In Stock, so it cannot be ordered either")
    void lowStockProductIsRefused() {
        E314115_Product beans = product("VEG004", E314115_Category.VEGETABLES, "390.00", 8, E314115_StockStatus.LOW_STOCK);
        validOrder().addProduct(beans, 1);
        E314115_OrderValidationException e = assertThrows(E314115_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().get(0).contains("Low Stock"));
    }

    @Test
    void quantityAboveStockIsRefused() {
        E314115_Product few = product("VEG009", E314115_Category.VEGETABLES, "500.00", 12, E314115_StockStatus.IN_STOCK);
        validOrder().addProduct(few, 13);
        E314115_OrderValidationException e = assertThrows(E314115_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().get(0).startsWith("Only 12 units"));
    }

    @Test
    void zeroQuantityIsRejectedStraightAway() {
        assertThrows(E314115_ValidationException.class, () -> builder.addProduct(carrots, 0));
    }

    @Test
    void sameDayDeliveryIsRefused() {
        validOrder().deliverOn(TODAY);
        E314115_OrderValidationException e = assertThrows(E314115_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().get(0).startsWith("Same-day delivery is not available"));
    }

    @Test
    void pastDateIsRefused() {
        validOrder().deliverOn(TODAY.minusDays(1));
        assertThrows(E314115_OrderValidationException.class, builder::build);
    }

    @Test
    @DisplayName("Boundary: tomorrow and exactly 14 days ahead are allowed, 15 days is not")
    void deliveryWindowBoundaries() {
        assertTrue(validOrder().deliverOn(TODAY.plusDays(1)).isValid());
        assertTrue(builder.deliverOn(TODAY.plusDays(14)).isValid());
        builder.deliverOn(TODAY.plusDays(15));
        assertTrue(builder.validate().get(0).contains("at most 14 days ahead"));
    }

    @Test
    void missingDateAndSlotAreBothReported() {
        builder.withOrderId("ORD00001").forCustomer(customer).addProduct(carrots, 5);
        E314115_OrderValidationException e = assertThrows(E314115_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().contains("Please choose a delivery date."));
        assertTrue(e.getProblems().contains("Please choose a delivery time slot."));
    }

    @Test
    @DisplayName("Boundary: LKR 1,999.99 of vegetables is below the minimum, LKR 2,000.00 is enough")
    void minimumOrderValueBoundary() {
        E314115_Product exact = product("VEG010", E314115_Category.VEGETABLES, "2000.00", 50, E314115_StockStatus.IN_STOCK);
        E314115_Product under = product("VEG011", E314115_Category.VEGETABLES, "1999.99", 50, E314115_StockStatus.IN_STOCK);
        builder.withOrderId("ORD00001").forCustomer(customer).deliverOn(TODAY.plusDays(2))
                .inTimeSlot(E314115_DeliveryTimeSlot.EVENING).addProduct(under, 1);
        assertTrue(builder.validate().get(0).contains("minimum order value"));
        builder.removeProduct(under).addProduct(exact, 1);
        assertTrue(builder.isValid());
    }

    @Test
    @DisplayName("A mixed order must reach the highest minimum of its categories")
    void mixedOrderUsesHighestMinimum() {
        // 2,400 of vegetables + 520 of dairy = 2,920 < dairy minimum 3,000
        validOrder().addProduct(milk, 1);
        assertTrue(builder.validate().get(0).contains("LKR 3,000.00"));
        builder.addProduct(milk, 1); // now 3,440
        assertTrue(builder.isValid());
    }

    @Test
    void addingSameProductTwiceAddsQuantities() {
        validOrder().addProduct(carrots, 2);
        assertEquals(7, builder.build().getLines().get(0).quantity());
    }

    @Test
    void orderKeepsPriceFromWhenItWasPlaced() {
        E314115_Order order = validOrder().build();
        carrots.setUnitPrice(new BigDecimal("999.00"));
        assertEquals(new BigDecimal("480.00"), order.getLines().get(0).unitPrice());
    }

    @Test
    void everyProblemIsReportedAtOnce() {
        builder.withOrderId("ORD00001"); // no customer, no products, no date, no slot
        assertEquals(4, builder.validate().size());
    }
}
