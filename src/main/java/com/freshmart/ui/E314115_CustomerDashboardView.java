package com.freshmart.ui;

import com.freshmart.model.E314115_Customer;
import com.freshmart.service.E314115_AppContext;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** Customer dashboard: shop, my orders, notifications and my account. */
public class E314115_CustomerDashboardView extends E314115_BaseView {

    private final E314115_Customer customer;
    private final String welcomeMessage;

    public E314115_CustomerDashboardView(E314115_AppContext context, E314115_Navigator navigator,
                                         E314115_Customer customer, String welcomeMessage) {
        super(context, navigator);
        this.customer = customer;
        this.welcomeMessage = welcomeMessage;
    }

    @Override
    public String getTitle() {
        return "FreshMart - Shop";
    }

    @Override
    protected String getUserCaption() {
        return customer.getFullName() + "  |  Customer";
    }

    @Override
    protected boolean isSignedIn() {
        return true;
    }

    @Override
    protected Node buildContent() {
        TabPane tabs = buildTabs("customerTabs", List.of(
                new E314115_ShopPane(context, customer),
                new E314115_OrderHistoryPane(context, customer),
                new E314115_NotificationsPane(context, customer),
                new E314115_AccountPane(context, customer)));
        if (welcomeMessage == null) {
            return tabs;
        }
        Label banner = new Label(welcomeMessage);
        banner.setId("welcomeBanner");
        banner.getStyleClass().add("welcome-banner");
        banner.setMaxWidth(Double.MAX_VALUE);
        VBox box = new VBox(8, banner, tabs);
        box.setPadding(new Insets(10, 0, 0, 0));
        VBox.setVgrow(tabs, Priority.ALWAYS);
        return box;
    }
}
