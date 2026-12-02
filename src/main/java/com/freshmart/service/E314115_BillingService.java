package com.freshmart.service;

import com.freshmart.builder.E314115_OrderBuilder;
import com.freshmart.decorator.E314115_Bill;
import com.freshmart.decorator.E314115_DeliveryFeeDecorator;
import com.freshmart.decorator.E314115_DiscountDecorator;
import com.freshmart.decorator.E314115_ProductTotalBill;
import com.freshmart.decorator.E314115_TaxDecorator;
import com.freshmart.model.E314115_Invoice;
import com.freshmart.model.E314115_Order;
import com.freshmart.strategy.E314115_PricingStrategyRegistry;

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
public class E314115_BillingService {

    private final E314115_PricingStrategyRegistry pricingStrategies;
    private final Clock clock;

    public E314115_BillingService(E314115_PricingStrategyRegistry pricingStrategies, Clock clock) {
        this.pricingStrategies = pricingStrategies;
        this.clock = clock;
    }

    public E314115_Bill createBill(E314115_Order order) {
        E314115_Bill bill = new E314115_ProductTotalBill(order);         // 1. product total
        bill = new E314115_DiscountDecorator(bill, pricingStrategies);    // 2. discount if eligible
        bill = new E314115_DeliveryFeeDecorator(bill, pricingStrategies); // 3. delivery fee
        bill = new E314115_TaxDecorator(bill, pricingStrategies);         // 4. tax by category
        return bill;                                                       // 5. getAmount() = final payable
    }

    /** Live bill for the cart, before the order is placed. */
    public E314115_Bill previewBill(E314115_OrderBuilder builder) {
        return createBill(builder.buildPreview());
    }

    /** Invoice numbers follow the order numbers: ORD00012 gets INV00012. */
    public E314115_Invoice createInvoice(E314115_Order order) {
        String invoiceNumber = "INV" + order.getOrderId().substring(3);
        return new E314115_Invoice(invoiceNumber, order, createBill(order), LocalDateTime.now(clock));
    }

    public E314115_PricingStrategyRegistry getPricingStrategies() {
        return pricingStrategies;
    }
}
