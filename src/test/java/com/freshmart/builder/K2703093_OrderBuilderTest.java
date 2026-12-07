package com.freshmart.builder;

import com.freshmart.exception.K2703093_OrderValidationException;
import com.freshmart.exception.K2703093_ValidationException;
import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_DeliveryTimeSlot;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;
import com.freshmart.model.K2703093_Product;
import com.freshmart.model.K2703093_StockStatus;
import com.freshmart.service.K2703093_TestClock;
import com.freshmart.strategy.K2703093_PricingStrategyRegistry;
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
class K2703093_OrderBuilderTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    private K2703093_OrderBuilder builder;
    private K2703093_Customer customer;
    private K2703093_Product carrots;   // 480.00, In Stock
    private K2703093_Product milk;      // 520.00, In Stock

    @BeforeEach
    void setUp() {
        K2703093_TestClock clock = new K2703093_TestClock(TODAY.atTime(10, 0));
        builder = new K2703093_OrderBuilder(clock, K2703093_PricingStrategyRegistry.createDefault());
        customer = new K2703093_Customer("200012345678", "Nimal Perera", "0771234567",
                "No. 25, Flower Road, Colombo 07", "nimal@gmail.com", "hash", TODAY);
        carrots = product("VEG001", K2703093_Category.VEGETABLES, "480.00", 100, K2703093_StockStatus.IN_STOCK);
        milk = product("DAI001", K2703093_Category.DAIRY, "520.00", 100, K2703093_StockStatus.IN_STOCK);
    }

    private static K2703093_Product product(String id, K2703093_Category category, String price, int qty,
                                           K2703093_StockStatus status) {
        return new K2703093_Product(id, id + " name", category, new BigDecimal(price), qty, status);
    }

    private K2703093_OrderBuilder validOrder() {
        return builder.withOrderId("ORD00001").forCustomer(customer)
                .addProduct(carrots, 5) // 2,400.00 >= vegetables minimum 2,000
                .deliverOn(TODAY.plusDays(1)).inTimeSlot(K2703093_DeliveryTimeSlot.MORNING);
    }

    @Test
    @DisplayName("A complete, valid order is built in the Placed state")
    void buildsValidOrder() {
        K2703093_Order order = validOrder().build();
        assertEquals("ORD00001", order.getOrderId());
        assertEquals(K2703093_OrderStatus.PLACED, order.getStatus());
        assertEquals(1, order.getLines().size());
        assertEquals(new BigDecimal("2400.00"), order.getProductTotal());
        assertEquals(K2703093_DeliveryTimeSlot.MORNING, order.getTimeSlot());
    }

    @Test
    void emptyOrderIsRefused() {
        builder.withOrderId("ORD00001").forCustomer(customer).deliverOn(TODAY.plusDays(1))
                .inTimeSlot(K2703093_DeliveryTimeSlot.MORNING);
        K2703093_OrderValidationException e = assertThrows(K2703093_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().contains("The order must contain at least one product."));
    }

    @Test
    void outOfStockProductIsRefused() {
        K2703093_Product onions = product("VEG005", K2703093_Category.VEGETABLES, "720.00", 0, K2703093_StockStatus.OUT_OF_STOCK);
        validOrder().addProduct(onions, 1);
        K2703093_OrderValidationException e = assertThrows(K2703093_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().get(0).contains("Out of Stock"));
    }

    @Test
    @DisplayName("Low Stock is not In Stock, so it cannot be ordered either")
    void lowStockProductIsRefused() {
        K2703093_Product beans = product("VEG004", K2703093_Category.VEGETABLES, "390.00", 8, K2703093_StockStatus.LOW_STOCK);
        validOrder().addProduct(beans, 1);
        K2703093_OrderValidationException e = assertThrows(K2703093_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().get(0).contains("Low Stock"));
    }

    @Test
    void quantityAboveStockIsRefused() {
        K2703093_Product few = product("VEG009", K2703093_Category.VEGETABLES, "500.00", 12, K2703093_StockStatus.IN_STOCK);
        validOrder().addProduct(few, 13);
        K2703093_OrderValidationException e = assertThrows(K2703093_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().get(0).startsWith("Only 12 units"));
    }

    @Test
    void zeroQuantityIsRejectedStraightAway() {
        assertThrows(K2703093_ValidationException.class, () -> builder.addProduct(carrots, 0));
    }

    @Test
    void sameDayDeliveryIsRefused() {
        validOrder().deliverOn(TODAY);
        K2703093_OrderValidationException e = assertThrows(K2703093_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().get(0).startsWith("Same-day delivery is not available"));
    }

    @Test
    void pastDateIsRefused() {
        validOrder().deliverOn(TODAY.minusDays(1));
        assertThrows(K2703093_OrderValidationException.class, builder::build);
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
        K2703093_OrderValidationException e = assertThrows(K2703093_OrderValidationException.class, builder::build);
        assertTrue(e.getProblems().contains("Please choose a delivery date."));
        assertTrue(e.getProblems().contains("Please choose a delivery time slot."));
    }

    @Test
    @DisplayName("Boundary: LKR 1,999.99 of vegetables is below the minimum, LKR 2,000.00 is enough")
    void minimumOrderValueBoundary() {
        K2703093_Product exact = product("VEG010", K2703093_Category.VEGETABLES, "2000.00", 50, K2703093_StockStatus.IN_STOCK);
        K2703093_Product under = product("VEG011", K2703093_Category.VEGETABLES, "1999.99", 50, K2703093_StockStatus.IN_STOCK);
        builder.withOrderId("ORD00001").forCustomer(customer).deliverOn(TODAY.plusDays(2))
                .inTimeSlot(K2703093_DeliveryTimeSlot.EVENING).addProduct(under, 1);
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
        K2703093_Order order = validOrder().build();
        carrots.setUnitPrice(new BigDecimal("999.00"));
        assertEquals(new BigDecimal("480.00"), order.getLines().get(0).unitPrice());
    }

    @Test
    void everyProblemIsReportedAtOnce() {
        builder.withOrderId("ORD00001"); // no customer, no products, no date, no slot
        assertEquals(4, builder.validate().size());
    }
}
