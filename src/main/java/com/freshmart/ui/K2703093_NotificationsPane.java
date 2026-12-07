package com.freshmart.ui;

import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_Notification;
import com.freshmart.service.K2703093_AppContext;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Customer: the notifications written automatically by the customer
 * notification observer whenever one of their orders changes status.
 */
public class K2703093_NotificationsPane extends K2703093_DashboardPane {

    private final K2703093_Customer customer;
    private final TableView<K2703093_Notification> table = new TableView<>();

    public K2703093_NotificationsPane(K2703093_AppContext context, K2703093_Customer customer) {
        super(context);
        this.customer = customer;
    }

    @Override
    public String getTitle() {
        return "Notifications";
    }

    @Override
    protected Node build() {
        table.setId("notificationTable");
        table.getColumns().add(K2703093_UiHelper.column("Received",
                n -> n.createdAt().format(K2703093_OrderManagementPane.DATE_TIME), 135));
        table.getColumns().add(K2703093_UiHelper.column("Order", K2703093_Notification::orderId, 85));
        table.getColumns().add(K2703093_UiHelper.orderStatusColumn(K2703093_Notification::status, 120));
        TableColumn<K2703093_Notification, String> message =
                K2703093_UiHelper.column("Message", K2703093_Notification::message, 620);
        table.getColumns().add(message);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No notifications yet. You will hear from us here when an order changes."));
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox card = new VBox(K2703093_UiHelper.sectionTitle("Order updates"),
                K2703093_UiHelper.hint("FreshMart tells you automatically when an order is placed, packed, out "
                        + "for delivery, delivered or cancelled. A copy is also sent to " + customer.getEmailAddress() + "."),
                table);
        card.getStyleClass().add("card");
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox page = new VBox(card);
        page.getStyleClass().add("page");
        return page;
    }

    @Override
    public void refresh() {
        table.setItems(FXCollections.observableArrayList(context.getNotifications(customer)));
    }
}
