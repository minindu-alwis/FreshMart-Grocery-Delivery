package com.freshmart.ui;

import com.freshmart.exception.E314115_FreshMartException;
import com.freshmart.model.E314115_EmailMessage;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderStatus;
import com.freshmart.service.E314115_AppContext;
import com.freshmart.util.E314115_MoneyFormatter;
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
public class E314115_OrderManagementPane extends E314115_DashboardPane {

    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("EEE dd MMM yyyy");

    private final ComboBox<Object> statusFilter = new ComboBox<>();
    private final TableView<E314115_Order> table = new TableView<>();
    private final ListView<String> outbox = new ListView<>();
    private final Button advanceButton = E314115_UiHelper.primaryButton("Next step", "advanceOrderButton");
    private final Button cancelButton = E314115_UiHelper.dangerButton("Cancel order", "adminCancelOrderButton");
    private final Button invoiceButton = E314115_UiHelper.secondaryButton("View invoice", "adminInvoiceButton");
    private final Label status = E314115_UiHelper.createStatusLabel("orderAdminStatus");

    public E314115_OrderManagementPane(E314115_AppContext context) {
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
        filters.addAll(List.of(E314115_OrderStatus.values()));
        statusFilter.setId("orderStatusFilter");
        statusFilter.setItems(FXCollections.observableArrayList(filters));
        statusFilter.getSelectionModel().selectFirst();
        statusFilter.setOnAction(event -> refresh());

        table.setId("adminOrderTable");
        table.getColumns().add(E314115_UiHelper.column("Order", E314115_Order::getOrderId, 85));
        table.getColumns().add(E314115_UiHelper.column("Customer", o -> o.getCustomer().getFullName(), 140));
        table.getColumns().add(E314115_UiHelper.column("Placed", o -> o.getPlacedAt().format(DATE_TIME), 130));
        table.getColumns().add(E314115_UiHelper.column("Delivery date", o -> o.getDeliveryDate().format(DATE), 115));
        table.getColumns().add(E314115_UiHelper.column("Time slot", o -> o.getTimeSlot().getDisplayName(), 165));
        table.getColumns().add(E314115_UiHelper.column("Items", o -> String.valueOf(o.getItemCount()), 50));
        table.getColumns().add(E314115_UiHelper.column("Payable", o -> E314115_MoneyFormatter.format(
                context.getBillingService().createBill(o).getAmount()), 110));
        table.getColumns().add(E314115_UiHelper.orderStatusColumn(E314115_Order::getStatus, 115));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, order) -> updateButtons(order));
        VBox.setVgrow(table, Priority.ALWAYS);

        advanceButton.setOnAction(event -> advance());
        cancelButton.setOnAction(event -> cancel());
        invoiceButton.setOnAction(event -> {
            E314115_Order order = table.getSelectionModel().getSelectedItem();
            E314115_InvoiceView.show(context.getBillingService().createInvoice(order), table.getScene().getWindow());
        });

        HBox top = new HBox(10, new Label("Show"), statusFilter, advanceButton, cancelButton, invoiceButton);
        top.setAlignment(Pos.CENTER_LEFT);
        VBox ordersCard = new VBox(E314115_UiHelper.sectionTitle("Customer orders"),
                E314115_UiHelper.hint("Orders move Placed > Packed > Out for Delivery > Delivered. "
                        + "They can be cancelled only before they are Out for Delivery."),
                top, table, status);
        ordersCard.getStyleClass().add("card");
        VBox.setVgrow(ordersCard, Priority.ALWAYS);

        outbox.setId("emailOutbox");
        outbox.setPrefHeight(150);
        VBox outboxCard = new VBox(E314115_UiHelper.sectionTitle("Customer e-mails sent (Observer)"),
                E314115_UiHelper.hint("Every status change is announced automatically to the customer, "
                        + "both in the app and by e-mail."), outbox);
        outboxCard.getStyleClass().add("card");

        VBox page = new VBox(12, ordersCard, outboxCard);
        page.getStyleClass().add("page");
        updateButtons(null);
        return page;
    }

    @Override
    public void refresh() {
        E314115_Order selected = table.getSelectionModel().getSelectedItem();
        Object filter = statusFilter.getValue();
        E314115_OrderStatus statusChoice = filter instanceof E314115_OrderStatus s ? s : null;
        table.setItems(FXCollections.observableArrayList(context.getOrderService().getAllOrders(statusChoice)));
        table.refresh();
        if (selected != null && table.getItems().contains(selected)) {
            table.getSelectionModel().select(selected);
        }
        updateButtons(table.getSelectionModel().getSelectedItem());

        List<String> mails = new ArrayList<>();
        for (E314115_EmailMessage message : context.getEmailOutbox().getMessages()) {
            mails.add(message.sentAt().format(DATE_TIME) + "   to " + message.recipient() + "   \"" + message.subject() + "\"");
        }
        outbox.setItems(FXCollections.observableArrayList(mails));
    }

    /** The state decides what the buttons say and whether they can be pressed. */
    private void updateButtons(E314115_Order order) {
        advanceButton.setText(order == null ? "Next step" : order.getState().nextActionLabel());
        advanceButton.setDisable(order == null || !order.canAdvance());
        cancelButton.setDisable(order == null || !order.canCancel());
        invoiceButton.setDisable(order == null);
    }

    private void advance() {
        E314115_Order order = table.getSelectionModel().getSelectedItem();
        try {
            E314115_OrderStatus before = order.getStatus();
            context.getOrderService().advanceOrder(order.getOrderId());
            refresh();
            E314115_UiHelper.showSuccess(status, order.getOrderId() + " moved from " + before + " to "
                    + order.getStatus() + ". The customer has been notified.");
        } catch (E314115_FreshMartException e) {
            E314115_UiHelper.showError(status, e.getMessage());
        }
    }

    private void cancel() {
        E314115_Order order = table.getSelectionModel().getSelectedItem();
        if (!E314115_UiHelper.confirm("Cancel order", "Cancel order " + order.getOrderId() + " for "
                + order.getCustomer().getFullName() + "? The items will go back to stock.")) {
            return;
        }
        try {
            context.getOrderService().cancelOrderAsAdministrator(order.getOrderId());
            refresh();
            E314115_UiHelper.showSuccess(status, order.getOrderId() + " was cancelled and the stock restored.");
        } catch (E314115_FreshMartException e) {
            E314115_UiHelper.showError(status, e.getMessage());
        }
    }
}
