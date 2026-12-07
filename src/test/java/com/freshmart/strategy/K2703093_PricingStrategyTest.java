package com.freshmart.strategy;

import com.freshmart.model.K2703093_Category;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Strategy pattern: each category strategy holds exactly the values of Table 1. */
class K2703093_PricingStrategyTest {

    private final K2703093_PricingStrategyRegistry registry = K2703093_PricingStrategyRegistry.createDefault();

    private void assertRow(K2703093_Category category, String fee, String minimum, String discount, String tax) {
        K2703093_PricingStrategy strategy = registry.strategyFor(category);
        assertEquals(0, strategy.getDeliveryFee().compareTo(new BigDecimal(fee)), "delivery fee");
        assertEquals(0, strategy.getMinimumOrderValue().compareTo(new BigDecimal(minimum)), "minimum order");
        assertEquals(0, strategy.getDiscountRate().compareTo(new BigDecimal(discount)), "discount rate");
        assertEquals(0, strategy.getTaxRate().compareTo(new BigDecimal(tax)), "tax rate");
    }

    @Test
    void tableOneValues() {
        assertRow(K2703093_Category.VEGETABLES, "300", "2000", "0.05", "0.05");
        assertRow(K2703093_Category.FRUITS, "350", "2500", "0.05", "0.05");
        assertRow(K2703093_Category.DAIRY, "400", "3000", "0.08", "0.08");
        assertRow(K2703093_Category.HOUSEHOLD_ESSENTIALS, "500", "4000", "0.10", "0.10");
    }

    @Test
    void discountAndTaxAreRoundedToCents() {
        K2703093_PricingStrategy dairy = registry.strategyFor(K2703093_Category.DAIRY);
        assertEquals(new BigDecimal("98.04"), dairy.calculateDiscount(new BigDecimal("1225.50"))); // 98.04
        assertEquals(new BigDecimal("0.04"), dairy.calculateTax(new BigDecimal("0.50")));          // 0.04
    }

    @Test
    void highestMinimumIsUsedForMixedCategories() {
        assertEquals(0, new BigDecimal("4000").compareTo(registry.minimumOrderValueFor(
                EnumSet.of(K2703093_Category.FRUITS, K2703093_Category.HOUSEHOLD_ESSENTIALS))));
    }

    @Test
    @DisplayName("A new rate is a new strategy object; the billing code does not change")
    void aChangedRateIsPickedUpWithoutTouchingBillingCode() {
        registry.register(new K2703093_CategoryPricingStrategy(K2703093_Category.FRUITS,
                "350.00", "2500.00", "0.07", "0.05") {
        });
        assertEquals(new BigDecimal("70.00"), registry.strategyFor(K2703093_Category.FRUITS)
                .calculateDiscount(new BigDecimal("1000.00")));
    }

    @Test
    void missingStrategyIsReportedClearly() {
        K2703093_PricingStrategyRegistry empty = new K2703093_PricingStrategyRegistry();
        assertThrows(IllegalStateException.class, () -> empty.strategyFor(K2703093_Category.DAIRY));
    }
}
