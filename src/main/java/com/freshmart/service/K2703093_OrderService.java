package com.freshmart.service;

import com.freshmart.builder.K2703093_OrderBuilder;
import com.freshmart.exception.K2703093_ValidationException;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderLine;
import com.freshmart.model.K2703093_OrderStatus;
import com.freshmart.model.K2703093_Product;
import com.freshmart.observer.K2703093_OrderObserver;
import com.freshmart.repository.K2703093_OrderRepository;
import com.freshmart.strategy.K2703093_PricingStrategyRegistry;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Places, moves on and cancels orders.
 *
 * This class joins the patterns together: it hands out builders, saves the
 * order the builder produced, attaches the observers to it, and asks the order
 * (and therefore its current state) to advance or cancel. It contains no
 * lifecycle rules of its own - those are all in the state classes.
 */
public class K2703093_OrderService {

    /** Newest order first; orders placed in the same minute fall back to the higher order number. */
    private static final Comparator<K2703093_Order> NEWEST_FIRST = Comparator
            .comparing(K2703093_Order::getPlacedAt)
            .thenComparing(K2703093_Order::getOrderId)
            .reversed();

    private final K2703093_ProductService productService;
    private final K2703093_OrderRepository orderRepository;
    private final K2703093_PricingStrategyRegistry pricingStrategies;
    private final Clock clock;
    private final List<K2703093_OrderObserver> standardObservers;
    // LinkedHashMap keeps orders in the order they were loaded/placed and gives O(1) look-up by ID
    private final Map<String, K2703093_Order> ordersById = new LinkedHashMap<>();

    public K2703093_OrderService(K2703093_ProductService productService, K2703093_OrderRepository orderRepository,
                                K2703093_PricingStrategyRegistry pricingStrategies, Clock clock,
                                List<K2703093_OrderObserver> standardObservers) {
        this.productService = productService;
        this.orderRepository = orderRepository;
        this.pricingStrategies = pricingStrategies;
        this.clock = clock;
        this.standardObservers = List.copyOf(standardObservers);
        for (K2703093_Order order : orderRepository.findAll()) {
            attachStandardObservers(order);
            ordersById.put(order.getOrderId(), order);
        }
    }

    /** A fresh builder (the customer's cart) already linked to the customer. */
    public K2703093_OrderBuilder newOrderBuilder(K2703093_Customer customer) {
        return new K2703093_OrderBuilder(clock, pricingStrategies).forCustomer(customer);
    }

    /**
     * Places the order: the builder checks every rule and creates the order,
     * the stock is reduced, the order is saved, and the observers send the
     * "placed" notification.
     */
    public K2703093_Order placeOrder(K2703093_OrderBuilder builder) {
        K2703093_Order order = builder.withOrderId(orderRepository.nextOrderId()).build();
        orderRepository.save(order);
        for (K2703093_OrderLine line : order.getLines()) {
            K2703093_Product product = productService.findProduct(line.productId()).orElseThrow();
            product.reduceStock(line.quantity());
            productService.saveStockChange(product);
        }
        attachStandardObservers(order);
        ordersById.put(order.getOrderId(), order);
        order.announcePlaced();
        return order;
    }

    /** Administrator: moves an order to its next stage (Placed, Packed, Out for Delivery, Delivered). */
    public K2703093_Order advanceOrder(String orderId) {
        K2703093_Order order = requireOrder(orderId);
        order.advance(); // the current state decides what "next" means, or refuses
        orderRepository.updateStatus(order);
        return order;
    }

    /** Customer: cancels one of their own orders, if the state still allows it. */
    public K2703093_Order cancelOrder(String orderId, K2703093_Customer customer) {
        K2703093_Order order = requireOrder(orderId);
        if (!order.getCustomer().equals(customer)) {
            throw new K2703093_ValidationException("You can only cancel your own orders.");
        }
        return cancel(order);
    }

    /** Administrator: cancels an order for a customer (e.g. when the customer phones the store). */
    public K2703093_Order cancelOrderAsAdministrator(String orderId) {
        return cancel(requireOrder(orderId));
    }

    private K2703093_Order cancel(K2703093_Order order) {
        order.cancel(); // Out for Delivery, Delivered and Cancelled states refuse
        orderRepository.updateStatus(order);
        // give the units back to stock; a product removed since then is skipped
        for (K2703093_OrderLine line : order.getLines()) {
            productService.findProduct(line.productId()).ifPresent(product -> {
                product.restoreStock(line.quantity());
                productService.saveStockChange(product);
            });
        }
        return order;
    }

    /** Order history for one customer, newest first. */
    public List<K2703093_Order> getOrderHistory(K2703093_Customer customer) {
        List<K2703093_Order> history = new ArrayList<>();
        for (K2703093_Order order : ordersById.values()) {
            if (order.getCustomer().equals(customer)) {
                history.add(order);
            }
        }
        history.sort(NEWEST_FIRST);
        return history;
    }

    /** All orders (administrator), newest first, optionally only one status. */
    public List<K2703093_Order> getAllOrders(K2703093_OrderStatus statusFilter) {
        List<K2703093_Order> orders = new ArrayList<>();
        for (K2703093_Order order : ordersById.values()) {
            if (statusFilter == null || order.getStatus() == statusFilter) {
                orders.add(order);
            }
        }
        orders.sort(NEWEST_FIRST);
        return orders;
    }

    public Optional<K2703093_Order> findOrder(String orderId) {
        return orderId == null ? Optional.empty() : Optional.ofNullable(ordersById.get(orderId.trim().toUpperCase()));
    }

    /** True if the product is in an order that is not yet Delivered or Cancelled. */
    public boolean isProductInOpenOrder(String productId) {
        for (K2703093_Order order : ordersById.values()) {
            boolean open = order.getStatus() != K2703093_OrderStatus.DELIVERED
                    && order.getStatus() != K2703093_OrderStatus.CANCELLED;
            if (open) {
                for (K2703093_OrderLine line : order.getLines()) {
                    if (line.productId().equals(productId)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void attachStandardObservers(K2703093_Order order) {
        for (K2703093_OrderObserver observer : standardObservers) {
            order.attach(observer);
        }
    }

    private K2703093_Order requireOrder(String orderId) {
        return findOrder(orderId).orElseThrow(
                () -> new K2703093_ValidationException("No order with reference " + orderId + " was found."));
    }
}
