package com.freshmart.state;

import com.freshmart.exception.E314115_InvalidStateTransitionException;
import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Customer;
import com.freshmart.model.E314115_DeliveryTimeSlot;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderLine;
import com.freshmart.model.E314115_OrderStatus;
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
class E314115_OrderStateTest {

    private E314115_Order order;

    @BeforeEach
    void setUp() {
        E314115_Customer customer = new E314115_Customer("200012345678", "Nimal Perera", "0771234567",
                "No. 25, Flower Road, Colombo 07", "nimal@gmail.com", "hash", LocalDate.of(2026, 12, 1));
        order = new E314115_Order("ORD00001", customer,
                List.of(new E314115_OrderLine("VEG001", "Carrots", E314115_Category.VEGETABLES, new BigDecimal("480.00"), 5)),
                LocalDate.of(2026, 12, 2), E314115_DeliveryTimeSlot.MORNING,
                LocalDateTime.of(2026, 12, 1, 10, 0), E314115_PlacedState.INSTANCE);
    }

    @Test
    void fullLifecycleInOrder() {
        assertEquals(E314115_OrderStatus.PLACED, order.getStatus());
        order.advance();
        assertEquals(E314115_OrderStatus.PACKED, order.getStatus());
        order.advance();
        assertEquals(E314115_OrderStatus.OUT_FOR_DELIVERY, order.getStatus());
        order.advance();
        assertEquals(E314115_OrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void placedOrderCanBeCancelled() {
        assertTrue(order.canCancel());
        order.cancel();
        assertEquals(E314115_OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void packedOrderCanStillBeCancelled() {
        order.advance();
        assertTrue(order.canCancel());
        order.cancel();
        assertEquals(E314115_OrderStatus.CANCELLED, order.getStatus());
    }

    @Test
    void outForDeliveryCannotBeCancelled() {
        order.advance();
        order.advance();
        assertFalse(order.canCancel());
        E314115_InvalidStateTransitionException e =
                assertThrows(E314115_InvalidStateTransitionException.class, order::cancel);
        assertTrue(e.getMessage().contains("already Out for Delivery"));
        assertEquals(E314115_OrderStatus.OUT_FOR_DELIVERY, order.getStatus()); // unchanged
    }

    @Test
    void deliveredOrderIsFinal() {
        order.advance();
        order.advance();
        order.advance();
        assertFalse(order.canAdvance());
        assertFalse(order.canCancel());
        assertThrows(E314115_InvalidStateTransitionException.class, order::advance);
        assertThrows(E314115_InvalidStateTransitionException.class, order::cancel);
    }

    @Test
    void cancelledOrderIsFinal() {
        order.cancel();
        assertThrows(E314115_InvalidStateTransitionException.class, order::advance);
        E314115_InvalidStateTransitionException e =
                assertThrows(E314115_InvalidStateTransitionException.class, order::cancel);
        assertTrue(e.getMessage().contains("already been cancelled"));
    }

    @Test
    void storedStatusGivesBackTheRightState() {
        for (E314115_OrderStatus status : E314115_OrderStatus.values()) {
            assertEquals(status, E314115_OrderState.forStatus(status).getStatus());
        }
        assertSame(E314115_PackedState.INSTANCE, E314115_OrderState.forStatus(E314115_OrderStatus.PACKED));
    }

    @Test
    void eachStateNamesTheNextAction() {
        assertEquals("Mark as Packed", E314115_PlacedState.INSTANCE.nextActionLabel());
        assertEquals("Send Out for Delivery", E314115_PackedState.INSTANCE.nextActionLabel());
        assertEquals("Mark as Delivered", E314115_OutForDeliveryState.INSTANCE.nextActionLabel());
        assertEquals("No further steps", E314115_DeliveredState.INSTANCE.nextActionLabel());
    }
}
