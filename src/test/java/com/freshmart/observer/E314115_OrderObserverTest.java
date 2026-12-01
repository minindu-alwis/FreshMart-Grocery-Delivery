package com.freshmart.observer;

import com.freshmart.exception.E314115_InvalidStateTransitionException;
import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Customer;
import com.freshmart.model.E314115_DeliveryTimeSlot;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderLine;
import com.freshmart.model.E314115_OrderStatus;
import com.freshmart.service.E314115_EmailOutbox;
import com.freshmart.service.E314115_TestClock;
import com.freshmart.state.E314115_PlacedState;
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
class E314115_OrderObserverTest {

    /** Records every call so the test can check what was sent. */
    private static class RecordingObserver implements E314115_OrderObserver {
        final List<String> calls = new ArrayList<>();

        @Override
        public void onOrderStatusChanged(E314115_Order order, E314115_OrderStatus previous, E314115_OrderStatus current) {
            calls.add(previous + "->" + current);
        }
    }

    private E314115_Order order;
    private RecordingObserver recorder;

    @BeforeEach
    void setUp() {
        E314115_Customer customer = new E314115_Customer("200012345678", "Nimal Perera", "0771234567",
                "No. 25, Flower Road, Colombo 07", "nimal@gmail.com", "hash", LocalDate.of(2026, 12, 1));
        order = new E314115_Order("ORD00001", customer,
                List.of(new E314115_OrderLine("VEG001", "Carrots", E314115_Category.VEGETABLES, new BigDecimal("480.00"), 5)),
                LocalDate.of(2026, 12, 2), E314115_DeliveryTimeSlot.MORNING,
                LocalDateTime.of(2026, 12, 1, 10, 0), E314115_PlacedState.INSTANCE);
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
        assertThrows(E314115_InvalidStateTransitionException.class, order::cancel);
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
        E314115_EmailOutbox outbox = new E314115_EmailOutbox();
        order.attach(new E314115_EmailNotificationObserver(outbox,
                new E314115_TestClock(LocalDateTime.of(2026, 12, 1, 10, 0))));
        order.advance();
        order.advance();
        assertEquals(2, outbox.size());
        assertEquals("nimal@gmail.com", outbox.getMessages().get(0).recipient());
        assertEquals("FreshMart order ORD00001: Out for Delivery", outbox.getMessages().get(0).subject());
        assertTrue(outbox.getMessages().get(0).body().contains("can no longer be cancelled"));
    }

    @Test
    void placedMessageHasNoPreviousStatus() {
        List<E314115_OrderStatus> previous = new ArrayList<>();
        order.attach((o, before, after) -> previous.add(before));
        order.announcePlaced();
        assertNull(previous.get(0));
    }
}
