package com.freshmart.service;

import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_Notification;
import com.freshmart.observer.K2703093_CustomerNotificationObserver;
import com.freshmart.observer.K2703093_EmailNotificationObserver;
import com.freshmart.repository.K2703093_AdministratorRepository;
import com.freshmart.repository.K2703093_CustomerRepository;
import com.freshmart.repository.K2703093_DatabaseManager;
import com.freshmart.repository.K2703093_NotificationRepository;
import com.freshmart.repository.K2703093_OrderRepository;
import com.freshmart.repository.K2703093_ProductRepository;
import com.freshmart.strategy.K2703093_PricingStrategyRegistry;

import java.time.Clock;
import java.util.List;

/**
 * Creates and wires every service in one place (a small "composition root").
 * The screens receive this object and never create repositories themselves,
 * and the tests build exactly the same object graph on an in-memory database
 * with a fixed clock.
 */
public class K2703093_AppContext {

    private final K2703093_DatabaseManager database;
    private final Clock clock;
    private final K2703093_PricingStrategyRegistry pricingStrategies;
    private final K2703093_ProductService productService;
    private final K2703093_CustomerService customerService;
    private final K2703093_OrderService orderService;
    private final K2703093_BillingService billingService;
    private final K2703093_AuthenticationService authenticationService;
    private final K2703093_NotificationRepository notificationRepository;
    private final K2703093_EmailOutbox emailOutbox;

    public K2703093_AppContext(K2703093_DatabaseManager database, Clock clock, boolean seedSampleData) {
        this.database = database;
        this.clock = clock;
        this.pricingStrategies = K2703093_PricingStrategyRegistry.createDefault();

        this.productService = new K2703093_ProductService(new K2703093_ProductRepository(database));
        this.customerService = new K2703093_CustomerService(new K2703093_CustomerRepository(database), clock);
        if (seedSampleData) {
            productService.seedDefaultProductsIfEmpty();
            customerService.seedDemoCustomerIfEmpty();
        }

        this.notificationRepository = new K2703093_NotificationRepository(database);
        this.emailOutbox = new K2703093_EmailOutbox();
        this.billingService = new K2703093_BillingService(pricingStrategies, clock);

        // the observers every order gets
        K2703093_OrderRepository orderRepository = new K2703093_OrderRepository(database, customerService::findCustomer);
        this.orderService = new K2703093_OrderService(productService, orderRepository, pricingStrategies, clock,
                List.of(new K2703093_CustomerNotificationObserver(notificationRepository, clock),
                        new K2703093_EmailNotificationObserver(emailOutbox, clock)));
        productService.setOpenOrderChecker(orderService::isProductInOpenOrder);

        this.authenticationService = new K2703093_AuthenticationService(new K2703093_AdministratorRepository(database));
        authenticationService.createDefaultAdministratorIfMissing();
    }

    public K2703093_ProductService getProductService() {
        return productService;
    }

    public K2703093_CustomerService getCustomerService() {
        return customerService;
    }

    public K2703093_OrderService getOrderService() {
        return orderService;
    }

    public K2703093_BillingService getBillingService() {
        return billingService;
    }

    public K2703093_AuthenticationService getAuthenticationService() {
        return authenticationService;
    }

    public K2703093_PricingStrategyRegistry getPricingStrategies() {
        return pricingStrategies;
    }

    public K2703093_EmailOutbox getEmailOutbox() {
        return emailOutbox;
    }

    /** The customer's notifications written by the notification observer, newest first. */
    public List<K2703093_Notification> getNotifications(K2703093_Customer customer) {
        return notificationRepository.findByCustomer(customer.getNic());
    }

    /** The clock every service uses; the screens read it so date pickers agree with the rules. */
    public Clock getClock() {
        return clock;
    }

    public void shutdown() {
        database.close();
    }
}
