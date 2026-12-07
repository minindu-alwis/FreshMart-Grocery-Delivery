package com.freshmart.decorator;

import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_DeliveryTimeSlot;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderLine;
import com.freshmart.service.K2703093_BillingService;
import com.freshmart.service.K2703093_TestClock;
import com.freshmart.state.K2703093_PlacedState;
import com.freshmart.strategy.K2703093_PricingStrategyRegistry;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Decorator pattern: the bill is built in layers in the order the case study
 * gives. Every expected value below was worked out by hand first (see the
 * test case tables in the report).
 */
class K2703093_BillDecoratorTest {

    private final K2703093_BillingService billing = new K2703093_BillingService(
            K2703093_PricingStrategyRegistry.createDefault(),
            new K2703093_TestClock(LocalDateTime.of(2026, 12, 1, 10, 0)));

    private static K2703093_Order orderOf(K2703093_OrderLine... lines) {
        K2703093_Customer customer = new K2703093_Customer("200012345678", "Nimal Perera", "0771234567",
                "No. 25, Flower Road, Colombo 07", "nimal@gmail.com", "hash", LocalDate.of(2026, 12, 1));
        return new K2703093_Order("ORD00001", customer, List.of(lines), LocalDate.of(2026, 12, 2),
                K2703093_DeliveryTimeSlot.MORNING, LocalDateTime.of(2026, 12, 1, 10, 0), K2703093_PlacedState.INSTANCE);
    }

    private static K2703093_OrderLine line(K2703093_Category category, String price, int quantity) {
        return new K2703093_OrderLine("X" + category.ordinal(), "Item", category, new BigDecimal(price), quantity);
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(new BigDecimal(expected), actual);
    }

    @Test
    void smallVegetableOrderHasNoDiscount() {
        // 5,000 + 0 discount + 300 delivery + 5% tax on 5,000 (250) = 5,550
        K2703093_Bill bill = billing.createBill(orderOf(line(K2703093_Category.VEGETABLES, "500.00", 10)));
        assertMoney("5550.00", bill.getAmount());
    }

    @Test
    void exactlyTenThousandIsNotAboveTheThreshold() {
        // 10,000 + 0 + 300 + 500 = 10,800
        K2703093_Bill bill = billing.createBill(orderOf(line(K2703093_Category.VEGETABLES, "1000.00", 10)));
        assertMoney("0.00", bill.getLines().get(1).amount());
        assertMoney("10800.00", bill.getAmount());
    }

    @Test
    void justAboveTenThousandGetsTheDiscount() {
        // 10,000.50: discount 500.03 -> 9,500.47, +300, tax 475.02 -> 10,275.49
        K2703093_Bill bill = billing.createBill(orderOf(
                line(K2703093_Category.VEGETABLES, "1000.00", 10), line(K2703093_Category.VEGETABLES, "0.50", 1)));
        assertMoney("-500.03", bill.getLines().get(1).amount());
        assertMoney("475.02", bill.getLines().get(3).amount());
        assertMoney("10275.49", bill.getAmount());
    }

    @Test
    void mixedOrderUsesEachCategorysRates() {
        // veg 6,000 + dairy 5,000 = 11,000 (> 10,000)
        // discount 300 + 400 = 700; delivery = max(300, 400) = 400
        // tax 5% of 5,700 = 285 + 8% of 4,600 = 368 -> 653
        // 11,000 - 700 + 400 + 653 = 11,353
        K2703093_Bill bill = billing.createBill(orderOf(
                line(K2703093_Category.VEGETABLES, "600.00", 10), line(K2703093_Category.DAIRY, "500.00", 10)));
        List<K2703093_BillLine> lines = bill.getLines();
        assertMoney("11000.00", lines.get(0).amount());
        assertMoney("-700.00", lines.get(1).amount());
        assertMoney("400.00", lines.get(2).amount());
        assertMoney("653.00", lines.get(3).amount());
        assertMoney("11353.00", bill.getAmount());
    }

    @Test
    void householdOrderAboveThreshold() {
        // 12,000 - 1,200 + 500 + 10% of 10,800 (1,080) = 12,380
        K2703093_Bill bill = billing.createBill(orderOf(line(K2703093_Category.HOUSEHOLD_ESSENTIALS, "1200.00", 10)));
        assertMoney("12380.00", bill.getAmount());
    }

    @Test
    void layersAreAppliedInTheCaseStudyOrder() {
        K2703093_Bill bill = billing.createBill(orderOf(line(K2703093_Category.FRUITS, "500.00", 6)));
        List<K2703093_BillLine> lines = bill.getLines();
        assertEquals(K2703093_BillStep.PRODUCT_TOTAL, lines.get(0).step());
        assertEquals(K2703093_BillStep.DISCOUNT, lines.get(1).step());
        assertEquals(K2703093_BillStep.DELIVERY_FEE, lines.get(2).step());
        assertEquals(K2703093_BillStep.TAX, lines.get(3).step());
        // running totals: 3,000 / 3,000 / 3,350 / 3,500
        assertMoney("3350.00", lines.get(2).runningTotal());
        assertMoney("3500.00", lines.get(3).runningTotal());
    }

    @Test
    void eachLayerWrapsTheOneBefore() {
        K2703093_Order order = orderOf(line(K2703093_Category.DAIRY, "1100.00", 10)); // 11,000
        K2703093_Bill base = new K2703093_ProductTotalBill(order);
        K2703093_PricingStrategyRegistry pricing = K2703093_PricingStrategyRegistry.createDefault();
        K2703093_Bill discounted = new K2703093_DiscountDecorator(base, pricing);
        K2703093_Bill delivered = new K2703093_DeliveryFeeDecorator(discounted, pricing);
        K2703093_Bill taxed = new K2703093_TaxDecorator(delivered, pricing);
        assertMoney("11000.00", base.getAmount());
        assertMoney("10120.00", discounted.getAmount()); // -880
        assertMoney("10520.00", delivered.getAmount());  // +400
        assertMoney("11329.60", taxed.getAmount());      // +8% of 10,120 = 809.60
        assertMoney("880.00", taxed.getDiscountFor(K2703093_Category.DAIRY));
    }
}
