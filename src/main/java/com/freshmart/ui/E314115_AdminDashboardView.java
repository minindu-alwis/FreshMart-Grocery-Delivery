package com.freshmart.ui;

import com.freshmart.model.E314115_Administrator;
import com.freshmart.service.E314115_AppContext;
import javafx.scene.Node;

import java.util.List;

/** Administrator dashboard: products and stock, inventory by category, orders, customers. */
public class E314115_AdminDashboardView extends E314115_BaseView {

    private final E314115_Administrator administrator;

    public E314115_AdminDashboardView(E314115_AppContext context, E314115_Navigator navigator,
                                      E314115_Administrator administrator) {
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
                new E314115_ProductManagementPane(context),
                new E314115_InventoryPane(context),
                new E314115_OrderManagementPane(context),
                new E314115_CustomerListPane(context)));
    }
}
