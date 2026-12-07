package com.freshmart.ui;

import com.freshmart.exception.K2703093_FreshMartException;
import com.freshmart.model.K2703093_EmailMessage;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderStatus;
import com.freshmart.service.K2703093_AppContext;
import com.freshmart.util.K2703093_MoneyFormatter;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Administrator: moves orders through their lifecycle. The text of the main
 * button comes from the order's current state ("Mark as Packed", "Send Out for
 * Delivery", ...), and every move triggers the observers, whose e-mails are
 * listed at the bottom of the screen.
 */
public class K2703093_OrderManagementPane extends K2703093_DashboardPane {

    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE dd MMM yyyy");

    private final ComboBox<Object> statusFilter = new ComboBox<>();
    private final TableView<K2703093_Order> table = new TableView<>();
    private final ListView<String> outbox = new ListView<>();
    private final Button advanceButton = K2703093_UiHelper.primaryButton("Next step", "advanceOrderButton");
    private final Button cancelButton = K2703093_UiHelper.dangerButton("Cancel order", "adminCancelOrderButton");
    private final Button invoiceButton = K2703093_UiHelper.secondaryButton("View invoice", "adminInvoiceButton");
    private final Label status = K2703093_UiHelper.createStatusLabel("orderAdminStatus");

    public K2703093_OrderManagementPane(K2703093_AppContext context) {
        super(context);
    }

    @Override
    public String getTitle() {
        return "Orders & deliveries";
    }

    @Override
    protected Node build() {
        List<Object> filters = new ArrayList<>();
        filters.add("All orders");
        filters.addAll(List.of(K2703093_OrderStatus.values()));
        statusFilter.setId("orderStatusFilter");
        statusFilter.setItems(FXCollections.observableArrayList(filters));
        statusFilter.getSelectionModel().selectFirst();
        statusFilter.setOnAction(event -> refresh());

        table.setId("adminOrderTable");
        table.getColumns().add(K2703093_UiHelper.column("Order", K2703093_Order::getOrderId, 85));
        table.getColumns().add(K2703093_UiHelper.column("Customer", o -> o.getCustomer().getFullName(), 140));
        table.getColumns().add(K2703093_UiHelper.column("Placed", o -> o.getPlacedAt().format(DATE_TIME), 130));
        table.getColumns().add(K2703093_UiHelper.column("Delivery date", o -> o.getDeliveryDate().format(DATE), 115));
        table.getColumns().add(K2703093_UiHelper.column("Time slot", o -> o.getTimeSlot().getDisplayName(), 165));
        table.getColumns().add(K2703093_UiHelper.column("Items", o -> String.valueOf(o.getItemCount()), 50));
        table.getColumns().add(K2703093_UiHelper.column("Payable", o -> K2703093_MoneyFormatter.format(
                context.getBillingService().createBill(o).getAmount()), 110));
        table.getColumns().add(K2703093_UiHelper.orderStatusColumn(K2703093_Order::getStatus, 115));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, order) -> updateButtons(order));
        VBox.setVgrow(table, Priority.ALWAYS);

        advanceButton.setOnAction(event -> advance());
        cancelButton.setOnAction(event -> cancel());
        invoiceButton.setOnAction(event -> {
            K2703093_Order order = table.getSelectionModel().getSelectedItem();
            K2703093_InvoiceView.show(context.getBillingService().createInvoice(order), table.getScene().getWindow());
        });

        HBox top = new HBox(10, new Label("Show"), statusFilter, advanceButton, cancelButton, invoiceButton);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox ordersCard = new VBox(K2703093_UiHelper.sectionTitle("Customer orders"),
                K2703093_UiHelper.hint("Orders move Placed > Packed > Out for Delivery > Delivered. "
                        + "They can be cancelled only before they are Out for Delivery."),
                top, table, status);
        ordersCard.getStyleClass().add("card");
        VBox.setVgrow(ordersCard, Priority.ALWAYS);

        outbox.setId("emailOutbox");
        outbox.setPrefHeight(150);
        VBox outboxCard = new VBox(K2703093_UiHelper.sectionTitle("Customer e-mails sent (Observer)"),
                K2703093_UiHelper.hint("Every status change is announced automatically to the customer, "
                        + "both in the app and by e-mail."), outbox);
        outboxCard.getStyleClass().add("card");

        VBox page = new VBox(12, ordersCard, outboxCard);
        page.getStyleClass().add("page");
        updateButtons(null);
        return page;
    }

    @Override
    public void refresh() {
        K2703093_Order selected = table.getSelectionModel().getSelectedItem();
        Object filter = statusFilter.getValue();
        K2703093_OrderStatus statusChoice = filter instanceof K2703093_OrderStatus s ? s : null;
        table.setItems(FXCollections.observableArrayList(context.getOrderService().getAllOrders(statusChoice)));
        table.refresh();
        if (selected != null && table.getItems().contains(selected)) {
            table.getSelectionModel().select(selected);
        }
        updateButtons(table.getSelectionModel().getSelectedItem());

        List<String> mails = new ArrayList<>();
        for (K2703093_EmailMessage message : context.getEmailOutbox().getMessages()) {
            mails.add(message.sentAt().format(DATE_TIME) + "   to " + message.recipient() + "   \"" + message.subject() + "\"");
        }
        outbox.setItems(FXCollections.observableArrayList(mails));
    }

    /** The state decides what the buttons say and whether they can be pressed. */
    private void updateButtons(K2703093_Order order) {
        advanceButton.setText(order == null ? "Next step" : order.getState().nextActionLabel());
        advanceButton.setDisable(order == null || !order.canAdvance());
        cancelButton.setDisable(order == null || !order.canCancel());
        invoiceButton.setDisable(order == null);
    }

    private void advance() {
        K2703093_Order order = table.getSelectionModel().getSelectedItem();
        try {
            K2703093_OrderStatus before = order.getStatus();
            context.getOrderService().advanceOrder(order.getOrderId());
            refresh();
            K2703093_UiHelper.showSuccess(status, order.getOrderId() + " moved from " + before + " to "
                    + order.getStatus() + ". The customer has been notified.");
        } catch (K2703093_FreshMartException e) {
            K2703093_UiHelper.showError(status, e.getMessage());
        }
    }

    private void cancel() {
        K2703093_Order order = table.getSelectionModel().getSelectedItem();
        if (!K2703093_UiHelper.confirm("Cancel order", "Cancel order " + order.getOrderId() + " for "
                + order.getCustomer().getFullName() + "? The items will go back to stock.")) {
            return;
        }
        try {
            context.getOrderService().cancelOrderAsAdministrator(order.getOrderId());
            refresh();
            K2703093_UiHelper.showSuccess(status, order.getOrderId() + " was cancelled and the stock restored.");
        } catch (K2703093_FreshMartException e) {
            K2703093_UiHelper.showError(status, e.getMessage());
        }
    }
}
