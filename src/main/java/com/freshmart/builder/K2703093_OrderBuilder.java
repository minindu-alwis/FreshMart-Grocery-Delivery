package com.freshmart.builder;

import com.freshmart.exception.K2703093_OrderValidationException;
import com.freshmart.exception.K2703093_ValidationException;
import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_DeliveryTimeSlot;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderLine;
import com.freshmart.model.K2703093_Product;
import com.freshmart.state.K2703093_OrderState;
import com.freshmart.state.K2703093_PlacedState;
import com.freshmart.strategy.K2703093_PricingStrategyRegistry;
import com.freshmart.util.K2703093_MoneyFormatter;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Builder pattern: puts a delivery order together step by step.
 *
 * The customer's shopping cart <i>is</i> this builder. Each screen action adds
 * one part (customer, products and quantities, delivery date, time slot), and
 * {@link #build()} only creates the order after every order rule has been
 * checked. An invalid order object can therefore never exist.
 *
 * <pre>
 *   K2703093_Order order = new K2703093_OrderBuilder(clock, pricing)
 *           .withOrderId("ORD00001")
 *           .forCustomer(customer)
 *           .addProduct(carrots, 3)
 *           .deliverOn(tomorrow)
 *           .inTimeSlot(K2703093_DeliveryTimeSlot.MORNING)
 *           .build();
 * </pre>
 */
public class K2703093_OrderBuilder {

    /** Deliveries can be booked up to two weeks ahead (assumption A8). */
    public static final int MAX_DAYS_AHEAD = 14;

    private final Clock clock;
    private final K2703093_PricingStrategyRegistry pricingStrategies;

    private String orderId;
    private K2703093_Customer customer;
    // LinkedHashMap: adding the same product twice adds to its quantity,
    // and products stay in the order the customer picked them
    private final Map<K2703093_Product, Integer> items = new LinkedHashMap<>();
    private LocalDate deliveryDate;
    private K2703093_DeliveryTimeSlot timeSlot;
    // every new order starts in the Placed state
    private final K2703093_OrderState initialState = K2703093_PlacedState.INSTANCE;

    public K2703093_OrderBuilder(Clock clock, K2703093_PricingStrategyRegistry pricingStrategies) {
        this.clock = clock;
        this.pricingStrategies = pricingStrategies;
    }

    // ------------------------------------------------------------------ building steps

    public K2703093_OrderBuilder withOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public K2703093_OrderBuilder forCustomer(K2703093_Customer customer) {
        this.customer = customer;
        return this;
    }

    /** Adds a product; adding one that is already there increases its quantity. */
    public K2703093_OrderBuilder addProduct(K2703093_Product product, int quantity) {
        if (product == null) {
            throw new K2703093_ValidationException("Please choose a product.");
        }
        if (quantity <= 0) {
            throw new K2703093_ValidationException("Quantity must be at least 1.");
        }
        items.merge(product, quantity, Integer::sum);
        return this;
    }

    /** Replaces the quantity of a product already in the order; 0 removes it. */
    public K2703093_OrderBuilder changeQuantity(K2703093_Product product, int quantity) {
        if (quantity <= 0) {
            items.remove(product);
        } else {
            items.put(product, quantity);
        }
        return this;
    }

    public K2703093_OrderBuilder removeProduct(K2703093_Product product) {
        items.remove(product);
        return this;
    }

    public K2703093_OrderBuilder deliverOn(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    public K2703093_OrderBuilder inTimeSlot(K2703093_DeliveryTimeSlot timeSlot) {
        this.timeSlot = timeSlot;
        return this;
    }

    /** Empties the products, e.g. after an order has been placed. */
    public K2703093_OrderBuilder clearProducts() {
        items.clear();
        return this;
    }

    // ------------------------------------------------------------------ validation

    /**
     * Checks every order rule and returns all the problems found (an empty list
     * means the order is valid). The screen uses this to explain to the
     * customer what to fix before they press "Place order".
     */
    public List<String> validate() {
        List<String> problems = new ArrayList<>();
        LocalDate today = LocalDate.now(clock);

        if (customer == null) {
            problems.add("A registered customer is required.");
        }

        // Order rule 2: at least one product
        if (items.isEmpty()) {
            problems.add("The order must contain at least one product.");
        }

        // Order rule 1: every selected product must be In Stock (and enough of it)
        for (Map.Entry<K2703093_Product, Integer> item : items.entrySet()) {
            K2703093_Product product = item.getKey();
            if (!product.isOrderable()) {
                problems.add(product.getProductName() + " (" + product.getProductId() + ") is "
                        + product.getStockStatus() + ". Only In Stock products can be ordered.");
            } else if (item.getValue() > product.getStockQuantity()) {
                problems.add("Only " + product.getStockQuantity() + " units of " + product.getProductName()
                        + " are available.");
            }
        }

        // Order rules 3 and 4: delivery date chosen, not today (no same-day delivery)
        if (deliveryDate == null) {
            problems.add("Please choose a delivery date.");
        } else if (deliveryDate.isBefore(today)) {
            problems.add("The delivery date cannot be in the past.");
        } else if (deliveryDate.isEqual(today)) {
            problems.add("Same-day delivery is not available. Please choose tomorrow or a later date.");
        } else if (deliveryDate.isAfter(today.plusDays(MAX_DAYS_AHEAD))) {
            problems.add("Deliveries can be booked at most " + MAX_DAYS_AHEAD + " days ahead.");
        }

        // Order rule 3: time slot chosen
        if (timeSlot == null) {
            problems.add("Please choose a delivery time slot.");
        }

        // Table 1: minimum order value of the categories in the order
        if (!items.isEmpty()) {
            BigDecimal minimum = pricingStrategies.minimumOrderValueFor(getCategories());
            BigDecimal total = getProductTotal();
            if (total.compareTo(minimum) < 0) {
                problems.add("The minimum order value for these products is " + K2703093_MoneyFormatter.format(minimum)
                        + ". Your products come to " + K2703093_MoneyFormatter.format(total) + ".");
            }
        }
        return problems;
    }

    public boolean isValid() {
        return validate().isEmpty();
    }

    /**
     * Final step: creates the order only if no rule is broken.
     *
     * @throws K2703093_OrderValidationException listing every broken rule
     */
    public K2703093_Order build() {
        List<String> problems = validate();
        if (orderId == null || orderId.isBlank()) {
            problems.add("The order has no order ID.");
        }
        if (!problems.isEmpty()) {
            throw new K2703093_OrderValidationException(problems);
        }
        List<K2703093_OrderLine> lines = new ArrayList<>();
        for (Map.Entry<K2703093_Product, Integer> item : items.entrySet()) {
            lines.add(K2703093_OrderLine.of(item.getKey(), item.getValue()));
        }
        return new K2703093_Order(orderId, customer, lines, deliveryDate, timeSlot,
                LocalDateTime.now(clock), initialState);
    }

    /**
     * A throw-away copy of the order used only to show the customer a live bill
     * while they shop. It is never saved, has no observers, and skips the rules
     * (the real {@link #build()} still checks them all).
     */
    public K2703093_Order buildPreview() {
        return new K2703093_Order("PREVIEW", customer, previewLines(), deliveryDate, timeSlot,
                LocalDateTime.now(clock), initialState);
    }

    // ------------------------------------------------------------------ read-only views for the screen

    public Map<K2703093_Product, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }

    public BigDecimal getProductTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<K2703093_Product, Integer> item : items.entrySet()) {
            total = total.add(item.getKey().getUnitPrice().multiply(BigDecimal.valueOf(item.getValue())));
        }
        return total;
    }

    public Set<K2703093_Category> getCategories() {
        Set<K2703093_Category> categories = EnumSet.noneOf(K2703093_Category.class);
        for (K2703093_Product product : items.keySet()) {
            categories.add(product.getCategory());
        }
        return categories;
    }

    /** A copy of the order lines as they would be if the order were placed now. */
    public List<K2703093_OrderLine> previewLines() {
        List<K2703093_OrderLine> lines = new ArrayList<>();
        for (Map.Entry<K2703093_Product, Integer> item : items.entrySet()) {
            lines.add(K2703093_OrderLine.of(item.getKey(), item.getValue()));
        }
        return lines;
    }

    public K2703093_Customer getCustomer() {
        return customer;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public K2703093_DeliveryTimeSlot getTimeSlot() {
        return timeSlot;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
