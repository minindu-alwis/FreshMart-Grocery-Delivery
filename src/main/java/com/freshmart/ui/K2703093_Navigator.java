package com.freshmart.ui;

import com.freshmart.model.K2703093_Administrator;
import com.freshmart.model.K2703093_Customer;

/**
 * Screen-switching contract. Views ask the navigator to move on instead of
 * creating each other directly, so no view needs to know how another is built.
 */
public interface K2703093_Navigator {

    void showLogin();

    void showRegistration();

    void showAdminDashboard(K2703093_Administrator administrator);

    void showCustomerDashboard(K2703093_Customer customer, String welcomeMessage);
}
