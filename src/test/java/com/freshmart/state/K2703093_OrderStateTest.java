package com.freshmart.state;

import com.freshmart.exception.K2703093_InvalidStateTransitionException;
import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_DeliveryTimeSlot;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderLine;
import com.freshmart.model.K2703093_OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** State pattern: allowed and refused transitions of the order lifecycle. */
class K2703093_OrderStateTest {

    private K2703093_Order order;

    @BeforeEach
    void setUp() {
        K2703093_Customer customer = new K2703093_Customer("200012345678", "Nimal Perera", "0771234567",
                "No. 25, Flower Road, Colombo 07", "nimal@gmail.com", "hash", LocalDate.of(2026, 12, 1));
        order = new K2703093_Order("ORD00001", customer,
                List.of(new K2703093_OrderLine("VEG001", "Carrots", K2703093_Category.VEGETABLES, new BigDecimal("480.00"), 5)),
                LocalDate.of(2026, 12, 2), K2703093_DeliveryTimeSlot.MORNING,
                LocalDateTime.of(2026, 12, 1, 10, 0), K2703093_PlacedState.INSTANCE);
    }

    @Test
    void fullLifecycleInOrder() {
        assertEquals(K2703093_OrderStatus.PLACED, order.getStatus());
        order.advance();
        assertEquals(K2703093_OrderStatus.PACKED, order.getStatus());
        order.advance();
        assertEquals(K2703093_OrderStatus.OUT_FOR_DELIVERY, order.getStatus());
        order.advance();
        assertEquals(K2703093_OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void placedOrderCanBeCancelled() {
        assertTrue(order.canCancel());
        order.cancel();
        assertEquals(K2703093_OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void packedOrderCanStillBeCancelled() {
        order.advance();
        assertTrue(order.canCancel());
        order.cancel();
        assertEquals(K2703093_OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void outForDeliveryCannotBeCancelled() {
        order.advance();
        order.advance();
        assertFalse(order.canCancel());
        K2703093_InvalidStateTransitionException e =
                assertThrows(K2703093_InvalidStateTransitionException.class, order::cancel);
        assertTrue(e.getMessage().contains("already Out for Delivery"));
        assertEquals(K2703093_OrderStatus.OUT_FOR_DELIVERY, order.getStatus()); // unchanged
    }

    @Test
    void deliveredOrderIsFinal() {
        order.advance();
        order.advance();
        order.advance();
        assertFalse(order.canAdvance());
        assertFalse(order.canCancel());
        assertThrows(K2703093_InvalidStateTransitionException.class, order::advance);
        assertThrows(K2703093_InvalidStateTransitionException.class, order::cancel);
    }

    @Test
    void cancelledOrderIsFinal() {
        order.cancel();
        assertThrows(K2703093_InvalidStateTransitionException.class, order::advance);
        K2703093_InvalidStateTransitionException e =
                assertThrows(K2703093_InvalidStateTransitionException.class, order::cancel);
        assertTrue(e.getMessage().contains("already been cancelled"));
    }

    @Test
    void storedStatusGivesBackTheRightState() {
        for (K2703093_OrderStatus status : K2703093_OrderStatus.values()) {
            assertEquals(status, K2703093_OrderState.forStatus(status).getStatus());
        }
        assertSame(K2703093_PackedState.INSTANCE, K2703093_OrderState.forStatus(K2703093_OrderStatus.PACKED));
    }

    @Test
    void eachStateNamesTheNextAction() {
        assertEquals("Mark as Packed", K2703093_PlacedState.INSTANCE.nextActionLabel());
        assertEquals("Send Out for Delivery", K2703093_PackedState.INSTANCE.nextActionLabel());
        assertEquals("Mark as Delivered", K2703093_OutForDeliveryState.INSTANCE.nextActionLabel());
        assertEquals("No further steps", K2703093_DeliveredState.INSTANCE.nextActionLabel());
    }
}
