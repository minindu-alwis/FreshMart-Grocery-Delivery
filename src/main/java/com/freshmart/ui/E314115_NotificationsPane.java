package com.freshmart.ui;

import com.freshmart.model.E314115_Customer;
import com.freshmart.model.E314115_Notification;
import com.freshmart.service.E314115_AppContext;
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
public class E314115_NotificationsPane extends E314115_DashboardPane {

    private final E314115_Customer customer;
    private final TableView<E314115_Notification> table = new TableView<>();

    public E314115_NotificationsPane(E314115_AppContext context, E314115_Customer customer) {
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
        table.getColumns().add(E314115_UiHelper.column("Received",
                n -> n.createdAt().format(E314115_OrderManagementPane.DATE_TIME), 135));
        table.getColumns().add(E314115_UiHelper.column("Order", E314115_Notification::orderId, 85));
        table.getColumns().add(E314115_UiHelper.orderStatusColumn(E314115_Notification::status, 120));
        TableColumn<E314115_Notification, String> message =
                E314115_UiHelper.column("Message", E314115_Notification::message, 620);
        table.getColumns().add(message);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("No notifications yet. You will hear from us here when an order changes."));
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox card = new VBox(E314115_UiHelper.sectionTitle("Order updates"),
                E314115_UiHelper.hint("FreshMart tells you automatically when an order is placed, packed, out "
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
