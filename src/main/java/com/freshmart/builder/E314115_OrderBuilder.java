package com.freshmart.builder;

import com.freshmart.exception.E314115_OrderValidationException;
import com.freshmart.exception.E314115_ValidationException;
import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Customer;
import com.freshmart.model.E314115_DeliveryTimeSlot;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderLine;
import com.freshmart.model.E314115_Product;
import com.freshmart.state.E314115_OrderState;
import com.freshmart.state.E314115_PlacedState;
import com.freshmart.strategy.E314115_PricingStrategyRegistry;
import com.freshmart.util.E314115_MoneyFormatter;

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
 *   E314115_Order order = new E314115_OrderBuilder(clock, pricing)
 *           .withOrderId("ORD00001")
 *           .forCustomer(customer)
 *           .addProduct(carrots, 3)
 *           .deliverOn(tomorrow)
 *           .inTimeSlot(E314115_DeliveryTimeSlot.MORNING)
 *           .build();
 * </pre>
 */
public class E314115_OrderBuilder {

    /** Deliveries can be booked up to two weeks ahead (assumption A8). */
    public static final int MAX_DAYS_AHEAD = 14;

    private final Clock clock;
    private final E314115_PricingStrategyRegistry pricingStrategies;

    private String orderId;
    private E314115_Customer customer;
    // LinkedHashMap: adding the same product twice adds to its quantity,
    // and products stay in the order the customer picked them
    private final Map<E314115_Product, Integer> items = new LinkedHashMap<>();
    private LocalDate deliveryDate;
    private E314115_DeliveryTimeSlot timeSlot;
    // every new order starts in the Placed state
    private final E314115_OrderState initialState = E314115_PlacedState.INSTANCE;

    public E314115_OrderBuilder(Clock clock, E314115_PricingStrategyRegistry pricingStrategies) {
        this.clock = clock;
        this.pricingStrategies = pricingStrategies;
    }

    // ------------------------------------------------------------------ building steps

    public E314115_OrderBuilder withOrderId(String orderId) {
        this.orderId = orderId;
        return this;
    }

    public E314115_OrderBuilder forCustomer(E314115_Customer customer) {
        this.customer = customer;
        return this;
    }

    /** Adds a product; adding one that is already there increases its quantity. */
    public E314115_OrderBuilder addProduct(E314115_Product product, int quantity) {
        if (product == null) {
            throw new E314115_ValidationException("Please choose a product.");
        }
        if (quantity <= 0) {
            throw new E314115_ValidationException("Quantity must be at least 1.");
        }
        items.merge(product, quantity, Integer::sum);
        return this;
    }

    /** Replaces the quantity of a product already in the order; 0 removes it. */
    public E314115_OrderBuilder changeQuantity(E314115_Product product, int quantity) {
        if (quantity <= 0) {
            items.remove(product);
        } else {
            items.put(product, quantity);
        }
        return this;
    }

    public E314115_OrderBuilder removeProduct(E314115_Product product) {
        items.remove(product);
        return this;
    }

    public E314115_OrderBuilder deliverOn(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
        return this;
    }

    public E314115_OrderBuilder inTimeSlot(E314115_DeliveryTimeSlot timeSlot) {
        this.timeSlot = timeSlot;
        return this;
    }

    /** Empties the products, e.g. after an order has been placed. */
    public E314115_OrderBuilder clearProducts() {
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
        for (Map.Entry<E314115_Product, Integer> item : items.entrySet()) {
            E314115_Product product = item.getKey();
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
                problems.add("The minimum order value for these products is " + E314115_MoneyFormatter.format(minimum)
                        + ". Your products come to " + E314115_MoneyFormatter.format(total) + ".");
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
     * @throws E314115_OrderValidationException listing every broken rule
     */
    public E314115_Order build() {
        List<String> problems = validate();
        if (orderId == null || orderId.isBlank()) {
            problems.add("The order has no order ID.");
        }
        if (!problems.isEmpty()) {
            throw new E314115_OrderValidationException(problems);
        }
        List<E314115_OrderLine> lines = new ArrayList<>();
        for (Map.Entry<E314115_Product, Integer> item : items.entrySet()) {
            lines.add(E314115_OrderLine.of(item.getKey(), item.getValue()));
        }
        return new E314115_Order(orderId, customer, lines, deliveryDate, timeSlot,
                LocalDateTime.now(clock), initialState);
    }

    /**
     * A throw-away copy of the order used only to show the customer a live bill
     * while they shop. It is never saved, has no observers, and skips the rules
     * (the real {@link #build()} still checks them all).
     */
    public E314115_Order buildPreview() {
        return new E314115_Order("PREVIEW", customer, previewLines(), deliveryDate, timeSlot,
                LocalDateTime.now(clock), initialState);
    }

    // ------------------------------------------------------------------ read-only views for the screen

    public Map<E314115_Product, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }

    public BigDecimal getProductTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<E314115_Product, Integer> item : items.entrySet()) {
            total = total.add(item.getKey().getUnitPrice().multiply(BigDecimal.valueOf(item.getValue())));
        }
        return total;
    }

    public Set<E314115_Category> getCategories() {
        Set<E314115_Category> categories = EnumSet.noneOf(E314115_Category.class);
        for (E314115_Product product : items.keySet()) {
            categories.add(product.getCategory());
        }
        return categories;
    }

    /** A copy of the order lines as they would be if the order were placed now. */
    public List<E314115_OrderLine> previewLines() {
        List<E314115_OrderLine> lines = new ArrayList<>();
        for (Map.Entry<E314115_Product, Integer> item : items.entrySet()) {
            lines.add(E314115_OrderLine.of(item.getKey(), item.getValue()));
        }
        return lines;
    }

    public E314115_Customer getCustomer() {
        return customer;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public E314115_DeliveryTimeSlot getTimeSlot() {
        return timeSlot;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }
}
