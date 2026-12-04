package com.freshmart.ui;

import com.freshmart.model.E314115_Administrator;
import com.freshmart.model.E314115_Customer;

/**
 * Screen-switching contract. Views ask the navigator to move on instead of
 * creating each other directly, so no view needs to know how another is built.
 */
public interface E314115_Navigator {

    void showLogin();

    void showRegistration();

    void showAdminDashboard(E314115_Administrator administrator);

    void showCustomerDashboard(E314115_Customer customer, String welcomeMessage);
}
