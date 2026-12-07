package com.freshmart.observer;

import com.freshmart.exception.K2703093_InvalidStateTransitionException;
import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_DeliveryTimeSlot;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderLine;
import com.freshmart.model.K2703093_OrderStatus;
import com.freshmart.service.K2703093_EmailOutbox;
import com.freshmart.service.K2703093_TestClock;
import com.freshmart.state.K2703093_PlacedState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Observer pattern: status changes reach every attached observer, and only real changes do. */
class K2703093_OrderObserverTest {

    /** Records every call so the test can check what was sent. */
    private static class RecordingObserver implements K2703093_OrderObserver {
        final List<String> calls = new ArrayList<>();

        @Override
        public void onOrderStatusChanged(K2703093_Order order, K2703093_OrderStatus previous, K2703093_OrderStatus current) {
            calls.add(previous + "->" + current);
        }
    }

    private K2703093_Order order;
    private RecordingObserver recorder;

    @BeforeEach
    void setUp() {
        K2703093_Customer customer = new K2703093_Customer("200012345678", "Nimal Perera", "0771234567",
                "No. 25, Flower Road, Colombo 07", "nimal@gmail.com", "hash", LocalDate.of(2026, 12, 1));
        order = new K2703093_Order("ORD00001", customer,
                List.of(new K2703093_OrderLine("VEG001", "Carrots", K2703093_Category.VEGETABLES, new BigDecimal("480.00"), 5)),
                LocalDate.of(2026, 12, 2), K2703093_DeliveryTimeSlot.MORNING,
                LocalDateTime.of(2026, 12, 1, 10, 0), K2703093_PlacedState.INSTANCE);
        recorder = new RecordingObserver();
        order.attach(recorder);
    }

    @Test
    void everyStatusChangeIsAnnounced() {
        order.announcePlaced();
        order.advance();
        order.advance();
        order.advance();
        assertEquals(List.of("null->Placed", "Placed->Packed", "Packed->Out for Delivery",
                "Out for Delivery->Delivered"), recorder.calls);
    }

    @Test
    void cancellationIsAnnounced() {
        order.cancel();
        assertEquals(List.of("Placed->Cancelled"), recorder.calls);
    }

    @Test
    void refusedTransitionSendsNothing() {
        order.advance();
        order.advance();
        recorder.calls.clear();
        assertThrows(K2703093_InvalidStateTransitionException.class, order::cancel);
        assertTrue(recorder.calls.isEmpty());
    }

    @Test
    void detachedObserverHearsNothing() {
        order.detach(recorder);
        order.advance();
        assertTrue(recorder.calls.isEmpty());
    }

    @Test
    void sameObserverIsNotAttachedTwice() {
        order.attach(recorder);
        assertEquals(1, order.getObserverCount());
    }

    @Test
    void emailObserverWritesToTheCustomer() {
        K2703093_EmailOutbox outbox = new K2703093_EmailOutbox();
        order.attach(new K2703093_EmailNotificationObserver(outbox,
                new K2703093_TestClock(LocalDateTime.of(2026, 12, 1, 10, 0))));
        order.advance();
        order.advance();
        assertEquals(2, outbox.size());
        assertEquals("nimal@gmail.com", outbox.getMessages().get(0).recipient());
        assertEquals("FreshMart order ORD00001: Out for Delivery", outbox.getMessages().get(0).subject());
        assertTrue(outbox.getMessages().get(0).body().contains("can no longer be cancelled"));
    }

    @Test
    void placedMessageHasNoPreviousStatus() {
        List<K2703093_OrderStatus> previous = new ArrayList<>();
        order.attach((o, before, after) -> previous.add(before));
        order.announcePlaced();
        assertNull(previous.get(0));
    }
}
