package com.freshmart.service;

import com.freshmart.builder.K2703093_OrderBuilder;
import com.freshmart.decorator.K2703093_Bill;
import com.freshmart.decorator.K2703093_DeliveryFeeDecorator;
import com.freshmart.decorator.K2703093_DiscountDecorator;
import com.freshmart.decorator.K2703093_ProductTotalBill;
import com.freshmart.decorator.K2703093_TaxDecorator;
import com.freshmart.model.K2703093_Invoice;
import com.freshmart.model.K2703093_Order;
import com.freshmart.strategy.K2703093_PricingStrategyRegistry;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * Builds bills and invoices.
 *
 * {@link #createBill} is the one place that decides the order of the layers,
 * and it follows the case study exactly: product total, then discount, then
 * delivery fee, then tax. The final payable amount is simply the amount of the
 * outermost layer.
 */
public class K2703093_BillingService {

    private final K2703093_PricingStrategyRegistry pricingStrategies;
    private final Clock clock;

    public K2703093_BillingService(K2703093_PricingStrategyRegistry pricingStrategies, Clock clock) {
        this.pricingStrategies = pricingStrategies;
        this.clock = clock;
    }

    public K2703093_Bill createBill(K2703093_Order order) {
        K2703093_Bill bill = new K2703093_ProductTotalBill(order);         // 1. product total
        bill = new K2703093_DiscountDecorator(bill, pricingStrategies);    // 2. discount if eligible
        bill = new K2703093_DeliveryFeeDecorator(bill, pricingStrategies); // 3. delivery fee
        bill = new K2703093_TaxDecorator(bill, pricingStrategies);         // 4. tax by category
        return bill;                                                       // 5. getAmount() = final payable
    }

    /** Live bill for the cart, before the order is placed. */
    public K2703093_Bill previewBill(K2703093_OrderBuilder builder) {
        return createBill(builder.buildPreview());
    }

    /** Invoice numbers follow the order numbers: ORD00012 gets INV00012. */
    public K2703093_Invoice createInvoice(K2703093_Order order) {
        String invoiceNumber = "INV" + order.getOrderId().substring(3);
        return new K2703093_Invoice(invoiceNumber, order, createBill(order), LocalDateTime.now(clock));
    }

    public K2703093_PricingStrategyRegistry getPricingStrategies() {
        return pricingStrategies;
    }
}
