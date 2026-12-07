package com.freshmart.service;

import com.freshmart.builder.K2703093_OrderBuilder;
import com.freshmart.exception.K2703093_InvalidStateTransitionException;
import com.freshmart.exception.K2703093_OrderValidationException;
import com.freshmart.exception.K2703093_ValidationException;
import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_DeliveryTimeSlot;
import com.freshmart.model.K2703093_Invoice;
import com.freshmart.model.K2703093_Notification;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;
import com.freshmart.model.K2703093_Product;
import com.freshmart.model.K2703093_StockStatus;
import com.freshmart.repository.K2703093_DatabaseManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Whole-system checks on an in-memory database: the services, the five
 * patterns and the SQLite storage working together.
 */
class K2703093_ServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    private K2703093_TestClock clock;
    private K2703093_AppContext context;
    private K2703093_Customer nimal;

    @BeforeEach
    void setUp() {
        clock = new K2703093_TestClock(TODAY.atTime(10, 0));
        context = new K2703093_AppContext(K2703093_DatabaseManager.initialise("jdbc:sqlite::memory:"), clock, true);
        nimal = context.getCustomerService().findCustomer(K2703093_CustomerService.DEMO_NIC).orElseThrow();
    }

    @AfterEach
    void tearDown() {
        context.shutdown();
    }

    private K2703093_Product product(String id) {
        return context.getProductService().findProduct(id).orElseThrow();
    }

    private K2703093_Order placeCarrotOrder(int quantity) {
        K2703093_OrderBuilder cart = context.getOrderService().newOrderBuilder(nimal)
                .addProduct(product("VEG001"), quantity)
                .deliverOn(TODAY.plusDays(1)).inTimeSlot(K2703093_DeliveryTimeSlot.AFTERNOON);
        return context.getOrderService().placeOrder(cart);
    }

    // ------------------------------------------------------------------ customers

    @Test
    void registerAndSignIn() {
        K2703093_Customer customer = context.getCustomerService().register("991234567v", "Dilini Silva",
                "077 123 4568", "12/3 Temple Road, Kandy", "Dilini@Gmail.com", "secret1", "secret1");
        assertEquals("991234567V", customer.getNic());
        assertEquals("0771234568", customer.getContactNumber());
        assertEquals("dilini@gmail.com", customer.getEmailAddress());
        assertEquals(customer, context.getCustomerService().login("991234567V", "secret1"));
    }

    @Test
    void duplicateNicAndEmailAreRefused() {
        assertThrows(K2703093_ValidationException.class, () -> context.getCustomerService().register(
                K2703093_CustomerService.DEMO_NIC, "Other Person", "0771111111", "Somewhere in Colombo",
                "other@gmail.com", "secret1", "secret1"));
        K2703093_ValidationException e = assertThrows(K2703093_ValidationException.class,
                () -> context.getCustomerService().register("199912345678", "Other Person", "0771111111",
                        "Somewhere in Colombo", "nimal.perera@gmail.com", "secret1", "secret1"));
        assertTrue(e.getMessage().contains("already used"));
    }

    @Test
    void invalidRegistrationDetailsAreRefused() {
        assertThrows(K2703093_ValidationException.class, () -> context.getCustomerService().register(
                "12345", "Dilini", "0771234568", "12/3 Temple Road, Kandy", "d@gmail.com", "secret1", "secret1"));
        assertThrows(K2703093_ValidationException.class, () -> context.getCustomerService().register(
                "199912345678", "Dilini", "0771234568", "Kandy", "d@gmail.com", "secret1", "secret1"));
        assertThrows(K2703093_ValidationException.class, () -> context.getCustomerService().register(
                "199912345678", "Dilini", "0771234568", "12/3 Temple Road, Kandy", "d@gmail.com", "secret1", "secret2"));
    }

    @Test
    void wrongPasswordIsRefused() {
        assertThrows(K2703093_ValidationException.class,
                () -> context.getCustomerService().login(K2703093_CustomerService.DEMO_NIC, "wrong"));
    }

    @Test
    void accountDetailsCanBeMaintained() {
        context.getCustomerService().updateDetails(nimal, "Nimal Perera", "0719876543",
                "No. 40, Galle Road, Colombo 03", "nimal.p@yahoo.com");
        assertEquals("No. 40, Galle Road, Colombo 03", nimal.getDeliveryAddress());
        context.getCustomerService().changePassword(nimal, K2703093_CustomerService.DEMO_PASSWORD, "newpass1", "newpass1");
        assertEquals(nimal, context.getCustomerService().login(K2703093_CustomerService.DEMO_NIC, "newpass1"));
    }

    // ------------------------------------------------------------------ products

    @Test
    void addUpdateAndRemoveProduct() {
        K2703093_Product leeks = context.getProductService().addProduct("veg006", "Cabbage (1 kg)",
                K2703093_Category.VEGETABLES, "310.50", "40", null);
        assertEquals("VEG006", leeks.getProductId());
        assertEquals(K2703093_StockStatus.IN_STOCK, leeks.getStockStatus());
        context.getProductService().updateProduct("VEG006", "Cabbage (1.5 kg)", K2703093_Category.VEGETABLES, "420");
        assertEquals(new BigDecimal("420.00"), product("VEG006").getUnitPrice());
        context.getProductService().removeProduct("VEG006");
        assertTrue(context.getProductService().findProduct("VEG006").isEmpty());
    }

    @Test
    void duplicateIdAndBadPriceAreRefused() {
        assertThrows(K2703093_ValidationException.class, () -> context.getProductService().addProduct("VEG001",
                "Copy", K2703093_Category.VEGETABLES, "100", "5", null));
        assertThrows(K2703093_ValidationException.class, () -> context.getProductService().addProduct("VEG099",
                "Free", K2703093_Category.VEGETABLES, "0", "5", null));
        assertThrows(K2703093_ValidationException.class, () -> context.getProductService().addProduct("VEG099",
                "Cents", K2703093_Category.VEGETABLES, "10.555", "5", null));
    }

    @Test
    void stockStatusFollowsQuantityUnlessChosen() {
        context.getProductService().updateStock("FRU001", "10", null);
        assertEquals(K2703093_StockStatus.LOW_STOCK, product("FRU001").getStockStatus());   // boundary: 10 = low
        context.getProductService().updateStock("FRU001", "11", null);
        assertEquals(K2703093_StockStatus.IN_STOCK, product("FRU001").getStockStatus());
        context.getProductService().updateStock("FRU001", "50", K2703093_StockStatus.OUT_OF_STOCK);
        assertEquals(K2703093_StockStatus.OUT_OF_STOCK, product("FRU001").getStockStatus()); // manual hold
        assertThrows(K2703093_ValidationException.class,
                () -> context.getProductService().updateStock("FRU001", "0", K2703093_StockStatus.IN_STOCK));
    }

    @Test
    void searchByIdAndByName() {
        assertEquals(List.of(product("DAI001")), context.getProductService().search("dai001", null));
        List<K2703093_Product> milk = context.getProductService().search("MILK", null);
        assertEquals(1, milk.size());
        assertEquals(4, context.getProductService().browseByCategory(K2703093_Category.FRUITS).size());
        assertTrue(context.getProductService().search("banana", K2703093_Category.DAIRY).isEmpty());
    }

    @Test
    void inventoryIsGroupedByCategory() {
        var inventory = context.getProductService().getInventoryByCategory();
        assertEquals(4, inventory.size());
        assertEquals(5, inventory.get(K2703093_Category.VEGETABLES).size());
        assertEquals(4, inventory.get(K2703093_Category.HOUSEHOLD_ESSENTIALS).size());
    }

    // ------------------------------------------------------------------ orders

    @Test
    void placingAnOrderReducesStockAndNotifies() {
        K2703093_Order order = placeCarrotOrder(5);
        assertEquals("ORD00001", order.getOrderId());
        assertEquals(115, product("VEG001").getStockQuantity());
        List<K2703093_Notification> notifications = context.getNotifications(nimal);
        assertEquals(1, notifications.size());
        assertEquals(K2703093_OrderStatus.PLACED, notifications.get(0).status());
        assertEquals(1, context.getEmailOutbox().size());
    }

    @Test
    void orderThatEmptiesStockMakesProductUnorderable() {
        K2703093_Order order = placeCarrotOrder(115); // 120 -> 5 units left
        assertEquals(K2703093_StockStatus.LOW_STOCK, product("VEG001").getStockStatus());
        context.getOrderService().cancelOrder(order.getOrderId(), nimal);
        assertEquals(120, product("VEG001").getStockQuantity());
        assertEquals(K2703093_StockStatus.IN_STOCK, product("VEG001").getStockStatus());
    }

    @Test
    void invalidCartIsNotSaved() {
        K2703093_OrderBuilder cart = context.getOrderService().newOrderBuilder(nimal)
                .addProduct(product("VEG001"), 5).deliverOn(TODAY).inTimeSlot(K2703093_DeliveryTimeSlot.MORNING);
        assertThrows(K2703093_OrderValidationException.class, () -> context.getOrderService().placeOrder(cart));
        assertTrue(context.getOrderService().getOrderHistory(nimal).isEmpty());
        assertEquals(120, product("VEG001").getStockQuantity());
    }

    @Test
    void lifecycleNotifiesCustomerEachTime() {
        K2703093_Order order = placeCarrotOrder(5);
        context.getOrderService().advanceOrder(order.getOrderId());
        context.getOrderService().advanceOrder(order.getOrderId());
        context.getOrderService().advanceOrder(order.getOrderId());
        assertEquals(K2703093_OrderStatus.DELIVERED, order.getStatus());
        List<K2703093_Notification> notifications = context.getNotifications(nimal);
        assertEquals(4, notifications.size());
        assertEquals(K2703093_OrderStatus.DELIVERED, notifications.get(0).status()); // newest first
    }

    @Test
    void customerCannotCancelOnceOutForDelivery() {
        K2703093_Order order = placeCarrotOrder(5);
        context.getOrderService().advanceOrder(order.getOrderId()); // Packed
        context.getOrderService().advanceOrder(order.getOrderId()); // Out for Delivery
        assertThrows(K2703093_InvalidStateTransitionException.class,
                () -> context.getOrderService().cancelOrder(order.getOrderId(), nimal));
        assertEquals(115, product("VEG001").getStockQuantity()); // stock not given back
    }

    @Test
    void customerCannotCancelSomeoneElsesOrder() {
        K2703093_Order order = placeCarrotOrder(5);
        K2703093_Customer other = context.getCustomerService().register("991234567V", "Dilini Silva",
                "0771234568", "12/3 Temple Road, Kandy", "dilini@gmail.com", "secret1", "secret1");
        assertThrows(K2703093_ValidationException.class,
                () -> context.getOrderService().cancelOrder(order.getOrderId(), other));
    }

    @Test
    void productInOpenOrderCannotBeRemoved() {
        K2703093_Order order = placeCarrotOrder(5);
        assertThrows(K2703093_ValidationException.class, () -> context.getProductService().removeProduct("VEG001"));
        context.getOrderService().cancelOrder(order.getOrderId(), nimal);
        context.getProductService().removeProduct("VEG001"); // allowed once the order is closed
        assertFalse(context.getProductService().findProduct("VEG001").isPresent());
    }

    @Test
    void historyIsNewestFirst() {
        placeCarrotOrder(5);
        clock.setTo(LocalDateTime.of(2026, 12, 1, 11, 0));
        placeCarrotOrder(6);
        List<K2703093_Order> history = context.getOrderService().getOrderHistory(nimal);
        assertEquals("ORD00002", history.get(0).getOrderId());
        assertEquals("ORD00001", history.get(1).getOrderId());
    }

    @Test
    void invoiceShowsEveryBillFigure() {
        // 10 x milk (5,200) + 10 x carrots (4,800) + 2 x laundry (2,300) = 12,300
        K2703093_OrderBuilder cart = context.getOrderService().newOrderBuilder(nimal)
                .addProduct(product("DAI001"), 10).addProduct(product("VEG001"), 10).addProduct(product("HH002"), 2)
                .deliverOn(TODAY.plusDays(3)).inTimeSlot(K2703093_DeliveryTimeSlot.EVENING);
        K2703093_Order order = context.getOrderService().placeOrder(cart);
        K2703093_Invoice invoice = context.getBillingService().createInvoice(order);
        assertEquals("INV00001", invoice.getInvoiceNumber());
        assertEquals(new BigDecimal("12300.00"), invoice.getProductTotal());
        // discount: 416 (dairy 8%) + 240 (veg 5%) + 230 (household 10%) = 886
        assertEquals(new BigDecimal("886.00"), invoice.getDiscountTotal());
        assertEquals(new BigDecimal("500.00"), invoice.getDeliveryFee());
        // tax: 8% of 4,784 = 382.72; 5% of 4,560 = 228.00; 10% of 2,070 = 207.00 -> 817.72
        assertEquals(new BigDecimal("817.72"), invoice.getTaxTotal());
        assertEquals(new BigDecimal("12731.72"), invoice.getFinalAmount());
    }

    @Test
    void ordersSurviveARestart() {
        K2703093_Order order = placeCarrotOrder(5);
        context.getOrderService().advanceOrder(order.getOrderId());
        // a second context on the same database reads everything back
        K2703093_AppContext reopened = new K2703093_AppContext(K2703093_DatabaseManager.getInstance(), clock, true);
        K2703093_Order loaded = reopened.getOrderService().findOrder("ORD00001").orElseThrow();
        assertEquals(K2703093_OrderStatus.PACKED, loaded.getStatus());
        assertEquals(5, loaded.getLines().get(0).quantity());
        assertEquals(115, reopened.getProductService().findProduct("VEG001").orElseThrow().getStockQuantity());
        assertEquals("ORD00002", context.getOrderService().placeOrder(context.getOrderService().newOrderBuilder(nimal)
                .addProduct(product("VEG001"), 5).deliverOn(TODAY.plusDays(1))
                .inTimeSlot(K2703093_DeliveryTimeSlot.MORNING)).getOrderId());
    }

    @Test
    void administratorSignIn() {
        assertEquals("admin", context.getAuthenticationService().login("Admin", "admin123").getUsername());
        assertThrows(K2703093_ValidationException.class,
                () -> context.getAuthenticationService().login("admin", "admin"));
    }
}
