package com.freshmart.ui;

import com.freshmart.model.K2703093_Customer;
import com.freshmart.service.K2703093_AppContext;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** Customer dashboard: shop, my orders, notifications and my account. */
public class K2703093_CustomerDashboardView extends K2703093_BaseView {

    private final K2703093_Customer customer;
    private final String welcomeMessage;

    public K2703093_CustomerDashboardView(K2703093_AppContext context, K2703093_Navigator navigator,
                                         K2703093_Customer customer, String welcomeMessage) {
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
                new K2703093_ShopPane(context, customer),
                new K2703093_OrderHistoryPane(context, customer),
                new K2703093_NotificationsPane(context, customer),
                new K2703093_AccountPane(context, customer)));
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
