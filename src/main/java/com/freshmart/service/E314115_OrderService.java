package com.freshmart.service;

import com.freshmart.builder.E314115_OrderBuilder;
import com.freshmart.exception.E314115_ValidationException;
import com.freshmart.model.E314115_Customer;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderLine;
import com.freshmart.model.E314115_OrderStatus;
import com.freshmart.model.E314115_Product;
import com.freshmart.observer.E314115_OrderObserver;
import com.freshmart.repository.E314115_OrderRepository;
import com.freshmart.strategy.E314115_PricingStrategyRegistry;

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
public class E314115_OrderService {

    /** Newest order first; orders placed in the same minute fall back to the higher order number. */
    private static final Comparator<E314115_Order> NEWEST_FIRST = Comparator
            .comparing(E314115_Order::getPlacedAt)
            .thenComparing(E314115_Order::getOrderId)
            .reversed();

    private final E314115_ProductService productService;
    private final E314115_OrderRepository orderRepository;
    private final E314115_PricingStrategyRegistry pricingStrategies;
    private final Clock clock;
    private final List<E314115_OrderObserver> standardObservers;
    // LinkedHashMap keeps orders in the order they were loaded/placed and gives O(1) look-up by ID
    private final Map<String, E314115_Order> ordersById = new LinkedHashMap<>();

    public E314115_OrderService(E314115_ProductService productService, E314115_OrderRepository orderRepository,
                                E314115_PricingStrategyRegistry pricingStrategies, Clock clock,
                                List<E314115_OrderObserver> standardObservers) {
        this.productService = productService;
        this.orderRepository = orderRepository;
        this.pricingStrategies = pricingStrategies;
        this.clock = clock;
        this.standardObservers = List.copyOf(standardObservers);
        for (E314115_Order order : orderRepository.findAll()) {
            attachStandardObservers(order);
            ordersById.put(order.getOrderId(), order);
        }
    }

    /** A fresh builder (the customer's cart) already linked to the customer. */
    public E314115_OrderBuilder newOrderBuilder(E314115_Customer customer) {
        return new E314115_OrderBuilder(clock, pricingStrategies).forCustomer(customer);
    }

    /**
     * Places the order: the builder checks every rule and creates the order,
     * the stock is reduced, the order is saved, and the observers send the
     * "placed" notification.
     */
    public E314115_Order placeOrder(E314115_OrderBuilder builder) {
        E314115_Order order = builder.withOrderId(orderRepository.nextOrderId()).build();
        orderRepository.save(order);
        for (E314115_OrderLine line : order.getLines()) {
            E314115_Product product = productService.findProduct(line.productId()).orElseThrow();
            product.reduceStock(line.quantity());
            productService.saveStockChange(product);
        }
        attachStandardObservers(order);
        ordersById.put(order.getOrderId(), order);
        order.announcePlaced();
        return order;
    }

    /** Administrator: moves an order to its next stage (Placed, Packed, Out for Delivery, Delivered). */
    public E314115_Order advanceOrder(String orderId) {
        E314115_Order order = requireOrder(orderId);
        order.advance(); // the current state decides what "next" means, or refuses
        orderRepository.updateStatus(order);
        return order;
    }

    /** Customer: cancels one of their own orders, if the state still allows it. */
    public E314115_Order cancelOrder(String orderId, E314115_Customer customer) {
        E314115_Order order = requireOrder(orderId);
        if (!order.getCustomer().equals(customer)) {
            throw new E314115_ValidationException("You can only cancel your own orders.");
        }
        return cancel(order);
    }

    /** Administrator: cancels an order for a customer (e.g. when the customer phones the store). */
    public E314115_Order cancelOrderAsAdministrator(String orderId) {
        return cancel(requireOrder(orderId));
    }

    private E314115_Order cancel(E314115_Order order) {
        order.cancel(); // Out for Delivery, Delivered and Cancelled states refuse
        orderRepository.updateStatus(order);
        // give the units back to stock; a product removed since then is skipped
        for (E314115_OrderLine line : order.getLines()) {
            productService.findProduct(line.productId()).ifPresent(product -> {
                product.restoreStock(line.quantity());
                productService.saveStockChange(product);
            });
        }
        return order;
    }

    /** Order history for one customer, newest first. */
    public List<E314115_Order> getOrderHistory(E314115_Customer customer) {
        List<E314115_Order> history = new ArrayList<>();
        for (E314115_Order order : ordersById.values()) {
            if (order.getCustomer().equals(customer)) {
                history.add(order);
            }
        }
        history.sort(NEWEST_FIRST);
        return history;
    }

    /** All orders (administrator), newest first, optionally only one status. */
    public List<E314115_Order> getAllOrders(E314115_OrderStatus statusFilter) {
        List<E314115_Order> orders = new ArrayList<>();
        for (E314115_Order order : ordersById.values()) {
            if (statusFilter == null || order.getStatus() == statusFilter) {
                orders.add(order);
            }
        }
        orders.sort(NEWEST_FIRST);
        return orders;
    }

    public Optional<E314115_Order> findOrder(String orderId) {
        return orderId == null ? Optional.empty() : Optional.ofNullable(ordersById.get(orderId.trim().toUpperCase()));
    }

    /** True if the product is in an order that is not yet Delivered or Cancelled. */
    public boolean isProductInOpenOrder(String productId) {
        for (E314115_Order order : ordersById.values()) {
            boolean open = order.getStatus() != E314115_OrderStatus.DELIVERED
                    && order.getStatus() != E314115_OrderStatus.CANCELLED;
            if (open) {
                for (E314115_OrderLine line : order.getLines()) {
                    if (line.productId().equals(productId)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private void attachStandardObservers(E314115_Order order) {
        for (E314115_OrderObserver observer : standardObservers) {
            order.attach(observer);
        }
    }

    private E314115_Order requireOrder(String orderId) {
        return findOrder(orderId).orElseThrow(
                () -> new E314115_ValidationException("No order with reference " + orderId + " was found."));
    }
}
