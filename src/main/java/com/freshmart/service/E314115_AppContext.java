package com.freshmart.service;

import com.freshmart.model.E314115_Customer;
import com.freshmart.model.E314115_Notification;
import com.freshmart.observer.E314115_CustomerNotificationObserver;
import com.freshmart.observer.E314115_EmailNotificationObserver;
import com.freshmart.repository.E314115_AdministratorRepository;
import com.freshmart.repository.E314115_CustomerRepository;
import com.freshmart.repository.E314115_DatabaseManager;
import com.freshmart.repository.E314115_NotificationRepository;
import com.freshmart.repository.E314115_OrderRepository;
import com.freshmart.repository.E314115_ProductRepository;
import com.freshmart.strategy.E314115_PricingStrategyRegistry;

import java.time.Clock;
import java.util.List;

/**
 * Creates and wires every service in one place (a small "composition root").
 * The screens receive this object and never create repositories themselves,
 * and the tests build exactly the same object graph on an in-memory database
 * with a fixed clock.
 */
public class E314115_AppContext {

    private final E314115_DatabaseManager database;
    private final Clock clock;
    private final E314115_PricingStrategyRegistry pricingStrategies;
    private final E314115_ProductService productService;
    private final E314115_CustomerService customerService;
    private final E314115_OrderService orderService;
    private final E314115_BillingService billingService;
    private final E314115_AuthenticationService authenticationService;
    private final E314115_NotificationRepository notificationRepository;
    private final E314115_EmailOutbox emailOutbox;

    public E314115_AppContext(E314115_DatabaseManager database, Clock clock, boolean seedSampleData) {
        this.database = database;
        this.clock = clock;
        this.pricingStrategies = E314115_PricingStrategyRegistry.createDefault();

        this.productService = new E314115_ProductService(new E314115_ProductRepository(database));
        this.customerService = new E314115_CustomerService(new E314115_CustomerRepository(database), clock);
        if (seedSampleData) {
            productService.seedDefaultProductsIfEmpty();
            customerService.seedDemoCustomerIfEmpty();
        }

        this.notificationRepository = new E314115_NotificationRepository(database);
        this.emailOutbox = new E314115_EmailOutbox();
        this.billingService = new E314115_BillingService(pricingStrategies, clock);

        // the observers every order gets
        E314115_OrderRepository orderRepository = new E314115_OrderRepository(database, customerService::findCustomer);
        this.orderService = new E314115_OrderService(productService, orderRepository, pricingStrategies, clock,
                List.of(new E314115_CustomerNotificationObserver(notificationRepository, clock),
                        new E314115_EmailNotificationObserver(emailOutbox, clock)));
        productService.setOpenOrderChecker(orderService::isProductInOpenOrder);

        this.authenticationService = new E314115_AuthenticationService(new E314115_AdministratorRepository(database));
        authenticationService.createDefaultAdministratorIfMissing();
    }

    public E314115_ProductService getProductService() {
        return productService;
    }

    public E314115_CustomerService getCustomerService() {
        return customerService;
    }

    public E314115_OrderService getOrderService() {
        return orderService;
    }

    public E314115_BillingService getBillingService() {
        return billingService;
    }

    public E314115_AuthenticationService getAuthenticationService() {
        return authenticationService;
    }

    public E314115_PricingStrategyRegistry getPricingStrategies() {
        return pricingStrategies;
    }

    public E314115_EmailOutbox getEmailOutbox() {
        return emailOutbox;
    }

    /** The customer's notifications written by the notification observer, newest first. */
    public List<E314115_Notification> getNotifications(E314115_Customer customer) {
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
