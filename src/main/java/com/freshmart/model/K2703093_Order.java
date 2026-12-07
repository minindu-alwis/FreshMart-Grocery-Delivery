package com.freshmart.model;

import com.freshmart.observer.K2703093_OrderObserver;
import com.freshmart.observer.K2703093_OrderSubject;
import com.freshmart.state.K2703093_OrderState;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A delivery order.
 *
 * Three of the five design patterns meet in this class:
 * - new orders are only created through {@code K2703093_OrderBuilder} (Builder),
 *   which checks every order rule first;
 * - the order is the <b>context</b> of the State pattern: it keeps a reference to
 *   its current state object and hands {@link #advance()} and {@link #cancel()}
 *   to that object, so no if/else on the status is needed here;
 * - the order is the <b>subject</b> of the Observer pattern: whenever its state
 *   changes it tells every attached observer.
 */
public class K2703093_Order implements K2703093_OrderSubject {

    private final String orderId;
    private final K2703093_Customer customer;
    private final List<K2703093_OrderLine> lines;
    private final LocalDate deliveryDate;
    private final K2703093_DeliveryTimeSlot timeSlot;
    private final LocalDateTime placedAt;
    private K2703093_OrderState state;

    // CopyOnWriteArrayList: an observer may detach itself while being notified
    private final List<K2703093_OrderObserver> observers = new CopyOnWriteArrayList<>();

    public K2703093_Order(String orderId, K2703093_Customer customer, List<K2703093_OrderLine> lines,
                         LocalDate deliveryDate, K2703093_DeliveryTimeSlot timeSlot,
                         LocalDateTime placedAt, K2703093_OrderState initialState) {
        this.orderId = orderId;
        this.customer = customer;
        this.lines = List.copyOf(lines); // the lines of a placed order never change
        this.deliveryDate = deliveryDate;
        this.timeSlot = timeSlot;
        this.placedAt = placedAt;
        this.state = initialState;
    }

    // ------------------------------------------------------------------ State pattern

    /** Moves the order to its next stage; the current state decides what that is. */
    public void advance() {
        state.advance(this);
    }

    /** Cancels the order if the current state allows it, otherwise the state refuses. */
    public void cancel() {
        state.cancel(this);
    }

    public boolean canCancel() {
        return state.canCancel();
    }

    public boolean canAdvance() {
        return state.canAdvance();
    }

    /**
     * Swaps the current state. It is called only by the state classes after they
     * have accepted a transition, and it is the single place observers are told.
     */
    public void changeState(K2703093_OrderState nextState) {
        K2703093_OrderStatus previousStatus = state.getStatus();
        this.state = nextState;
        notifyObservers(previousStatus, nextState.getStatus());
    }

    public K2703093_OrderState getState() {
        return state;
    }

    public K2703093_OrderStatus getStatus() {
        return state.getStatus();
    }

    // ------------------------------------------------------------------ Observer pattern

    @Override
    public void attach(K2703093_OrderObserver observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void detach(K2703093_OrderObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(K2703093_OrderStatus previousStatus, K2703093_OrderStatus newStatus) {
        for (K2703093_OrderObserver observer : observers) {
            observer.onOrderStatusChanged(this, previousStatus, newStatus);
        }
    }

    /** Sends the first notification ("placed") once the new order has been saved. */
    public void announcePlaced() {
        notifyObservers(null, getStatus());
    }

    public int getObserverCount() {
        return observers.size();
    }

    // ------------------------------------------------------------------ order values

    /** Step 1 of the bill: sum of (Unit Price x Quantity) over every line. */
    public BigDecimal getProductTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (K2703093_OrderLine line : lines) {
            total = total.add(line.lineTotal());
        }
        return total;
    }

    /**
     * Product value per category. EnumMap keeps the categories in their natural
     * order and is backed by a small array, so it is faster than a HashMap here.
     */
    public Map<K2703093_Category, BigDecimal> getSubtotalsByCategory() {
        Map<K2703093_Category, BigDecimal> subtotals = new EnumMap<>(K2703093_Category.class);
        for (K2703093_OrderLine line : lines) {
            subtotals.merge(line.category(), line.lineTotal(), BigDecimal::add);
        }
        return subtotals;
    }

    public int getItemCount() {
        int count = 0;
        for (K2703093_OrderLine line : lines) {
            count += line.quantity();
        }
        return count;
    }

    public String getOrderId() {
        return orderId;
    }

    public K2703093_Customer getCustomer() {
        return customer;
    }

    public List<K2703093_OrderLine> getLines() {
        return lines;
    }

    public LocalDate getDeliveryDate() {
        return deliveryDate;
    }

    public K2703093_DeliveryTimeSlot getTimeSlot() {
        return timeSlot;
    }

    public LocalDateTime getPlacedAt() {
        return placedAt;
    }

    @Override
    public String toString() {
        return orderId + " (" + getStatus() + ")";
    }
}
