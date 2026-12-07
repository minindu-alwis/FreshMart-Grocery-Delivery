package com.freshmart.ui;

import com.freshmart.model.K2703093_Administrator;
import com.freshmart.service.K2703093_AppContext;
import javafx.scene.Node;

import java.util.List;

/** Administrator dashboard: products and stock, inventory by category, orders, customers. */
public class K2703093_AdminDashboardView extends K2703093_BaseView {

    private final K2703093_Administrator administrator;

    public K2703093_AdminDashboardView(K2703093_AppContext context, K2703093_Navigator navigator,
                                      K2703093_Administrator administrator) {
        super(context, navigator);
        this.administrator = administrator;
    }

    @Override
    public String getTitle() {
        return "FreshMart - Administrator";
    }

    @Override
    protected String getUserCaption() {
        return administrator.getFullName() + "  |  Administrator";
    }

    @Override
    protected boolean isSignedIn() {
        return true;
    }

    @Override
    protected Node buildContent() {
        return buildTabs("adminTabs", List.of(
                new K2703093_ProductManagementPane(context),
                new K2703093_InventoryPane(context),
                new K2703093_OrderManagementPane(context),
                new K2703093_CustomerListPane(context)));
    }
}
