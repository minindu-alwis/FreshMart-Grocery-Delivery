package com.freshmart.ui;

import com.freshmart.exception.K2703093_FreshMartException;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_OrderLine;
import com.freshmart.service.K2703093_AppContext;
import com.freshmart.util.K2703093_MoneyFormatter;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Customer: view order history and cancel eligible orders. The Cancel button
 * is only enabled when the order's current state says it can be cancelled,
 * and the state checks the rule again when the button is pressed.
 */
public class K2703093_OrderHistoryPane extends K2703093_DashboardPane {

    private final K2703093_Customer customer;
    private final TableView<K2703093_Order> orderTable = new TableView<>();
    private final TableView<K2703093_OrderLine> lineTable = new TableView<>();
    private final Button cancelButton = K2703093_UiHelper.dangerButton("Cancel order", "cancelOrderButton");
    private final Button invoiceButton = K2703093_UiHelper.secondaryButton("View invoice", "historyInvoiceButton");
    private final Label status = K2703093_UiHelper.createStatusLabel("historyStatus");
    private final Label detailTitle = K2703093_UiHelper.sectionTitle("Order details");

    public K2703093_OrderHistoryPane(K2703093_AppContext context, K2703093_Customer customer) {
        super(context);
        this.customer = customer;
    }

    @Override
    public String getTitle() {
        return "My orders";
    }

    @Override
    protected Node build() {
        orderTable.setId("historyTable");
        orderTable.getColumns().add(K2703093_UiHelper.column("Order", K2703093_Order::getOrderId, 85));
        orderTable.getColumns().add(K2703093_UiHelper.column("Placed on",
                o -> o.getPlacedAt().format(K2703093_OrderManagementPane.DATE_TIME), 135));
        orderTable.getColumns().add(K2703093_UiHelper.column("Delivery date",
                o -> o.getDeliveryDate().format(K2703093_OrderManagementPane.DATE), 120));
        orderTable.getColumns().add(K2703093_UiHelper.column("Time slot", o -> o.getTimeSlot().getDisplayName(), 170));
        orderTable.getColumns().add(K2703093_UiHelper.column("Items", o -> String.valueOf(o.getItemCount()), 55));
        orderTable.getColumns().add(K2703093_UiHelper.column("Amount", o -> K2703093_MoneyFormatter.format(
                context.getBillingService().createBill(o).getAmount()), 115));
        orderTable.getColumns().add(K2703093_UiHelper.orderStatusColumn(K2703093_Order::getStatus, 120));
        orderTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        orderTable.setPlaceholder(new Label("You have not placed any orders yet."));
        orderTable.getSelectionModel().selectedItemProperty().addListener((obs, old, order) -> showDetails(order));
        VBox.setVgrow(orderTable, Priority.ALWAYS);

        lineTable.setId("historyLineTable");
        lineTable.getColumns().add(K2703093_UiHelper.column("Product ID", K2703093_OrderLine::productId, 90));
        lineTable.getColumns().add(K2703093_UiHelper.column("Product", K2703093_OrderLine::productName, 220));
        lineTable.getColumns().add(K2703093_UiHelper.column("Category", l -> l.category().getDisplayName(), 150));
        lineTable.getColumns().add(K2703093_UiHelper.column("Unit price", l -> K2703093_MoneyFormatter.format(l.unitPrice()), 110));
        lineTable.getColumns().add(K2703093_UiHelper.column("Qty", l -> String.valueOf(l.quantity()), 50));
        lineTable.getColumns().add(K2703093_UiHelper.column("Line total", l -> K2703093_MoneyFormatter.format(l.lineTotal()), 110));
        lineTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        lineTable.setPrefHeight(170);

        cancelButton.setOnAction(event -> cancelSelected());
        invoiceButton.setOnAction(event -> K2703093_InvoiceView.show(context.getBillingService()
                .createInvoice(orderTable.getSelectionModel().getSelectedItem()), orderTable.getScene().getWindow()));
        HBox buttons = new HBox(10, invoiceButton, cancelButton);
        buttons.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(K2703093_UiHelper.sectionTitle("Order history"),
                K2703093_UiHelper.hint("Newest orders first. An order can be cancelled while it is Placed or "
                        + "Packed - once it is Out for Delivery it can no longer be cancelled."),
                orderTable, buttons, status, detailTitle, lineTable);
        card.getStyleClass().add("card");
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox page = new VBox(card);
        page.getStyleClass().add("page");
        showDetails(null);
        return page;
    }

    @Override
    public void refresh() {
        K2703093_Order selected = orderTable.getSelectionModel().getSelectedItem();
        orderTable.setItems(FXCollections.observableArrayList(context.getOrderService().getOrderHistory(customer)));
        orderTable.refresh();
        if (selected != null && orderTable.getItems().contains(selected)) {
            orderTable.getSelectionModel().select(selected);
        }
        showDetails(orderTable.getSelectionModel().getSelectedItem());
    }

    private void showDetails(K2703093_Order order) {
        invoiceButton.setDisable(order == null);
        cancelButton.setDisable(order == null || !order.canCancel());
        if (order == null) {
            detailTitle.setText("Order details (select an order)");
            lineTable.setItems(FXCollections.observableArrayList());
        } else {
            detailTitle.setText("Order details - " + order.getOrderId() + " (" + order.getStatus() + ")");
            lineTable.setItems(FXCollections.observableArrayList(order.getLines()));
        }
    }

    private void cancelSelected() {
        K2703093_Order order = orderTable.getSelectionModel().getSelectedItem();
        if (!K2703093_UiHelper.confirm("Cancel order", "Are you sure you want to cancel order "
                + order.getOrderId() + "?")) {
            return;
        }
        try {
            context.getOrderService().cancelOrder(order.getOrderId(), customer);
            refresh();
            K2703093_UiHelper.showSuccess(status, "Order " + order.getOrderId()
                    + " has been cancelled. Nothing is payable for it.");
        } catch (K2703093_FreshMartException e) {
            refresh();
            K2703093_UiHelper.showError(status, e.getMessage());
        }
    }

    /** Selects an order by ID (used by the screenshot tool). */
    public void select(String orderId) {
        for (K2703093_Order order : orderTable.getItems()) {
            if (order.getOrderId().equals(orderId)) {
                orderTable.getSelectionModel().select(order);
            }
        }
    }
}
