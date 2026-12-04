package com.freshmart.ui;

import com.freshmart.model.E314115_Customer;
import com.freshmart.model.E314115_Invoice;
import com.freshmart.model.E314115_Order;
import com.freshmart.model.E314115_OrderLine;
import com.freshmart.util.E314115_MoneyFormatter;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.time.format.DateTimeFormatter;

/**
 * The detailed invoice: customer details, product details (ID, name, category,
 * unit price, quantity), product total, discounts applied, delivery fee, tax
 * added and the final payable amount.
 */
public class E314115_InvoiceView {

    private static final DateTimeFormatter ISSUED = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private final E314115_Invoice invoice;

    public E314115_InvoiceView(E314115_Invoice invoice) {
        this.invoice = invoice;
    }

    /** Opens the invoice in its own window on top of the dashboard. */
    public static void show(E314115_Invoice invoice, Window owner) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("Invoice " + invoice.getInvoiceNumber());
        E314115_InvoiceView view = new E314115_InvoiceView(invoice);
        Scene scene = new Scene(view.createContent(stage::close), 760, 720);
        scene.getStylesheets().add(E314115_FreshMartApp.stylesheet());
        stage.setScene(scene);
        stage.show();
    }

    public Parent createContent(Runnable onClose) {
        E314115_Order order = invoice.getOrder();
        E314115_Customer customer = invoice.getCustomer();

        Label title = new Label("FreshMart - Tax Invoice");
        title.getStyleClass().add("invoice-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, title, spacer);
        header.setAlignment(Pos.CENTER_LEFT);
        if (invoice.isCancelled()) {
            Label stamp = new Label("CANCELLED - nothing payable");
            stamp.getStyleClass().add("cancelled-stamp");
            header.getChildren().add(stamp);
        }

        GridPane info = new GridPane();
        info.setHgap(30);
        info.setVgap(4);
        info.addRow(0, pair("Invoice number", invoice.getInvoiceNumber()), pair("Order reference", order.getOrderId()));
        info.addRow(1, pair("Issued", invoice.getIssuedAt().format(ISSUED)), pair("Order status", order.getStatus().getDisplayName()));
        info.addRow(2, pair("Delivery date", order.getDeliveryDate().format(E314115_OrderManagementPane.DATE)),
                pair("Time slot", order.getTimeSlot().getDisplayName()));

        GridPane customerGrid = new GridPane();
        customerGrid.setHgap(30);
        customerGrid.setVgap(4);
        customerGrid.addRow(0, pair("Name", customer.getFullName()), pair("NIC", customer.getNic()));
        customerGrid.addRow(1, pair("Contact number", customer.getContactNumber()), pair("Email", customer.getEmailAddress()));
        customerGrid.add(pair("Delivery address", customer.getDeliveryAddress()), 0, 2, 2, 1);

        VBox content = new VBox(10, header, info,
                E314115_UiHelper.sectionTitle("Customer details"), customerGrid,
                E314115_UiHelper.sectionTitle("Product details"), productGrid(order),
                E314115_UiHelper.sectionTitle("Bill calculation"), E314115_BillView.create(invoice.getBill(), false),
                E314115_UiHelper.hint("Discount: orders above LKR 10,000 receive each category's discount on the "
                        + "product value before tax. Tax is charged per category on the discounted product value."));
        content.setId("invoiceContent");
        content.getStyleClass().add("card");

        Button close = E314115_UiHelper.secondaryButton("Close", "closeInvoiceButton");
        close.setOnAction(event -> onClose.run());
        HBox buttons = new HBox(close);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        VBox page = new VBox(10, content, buttons);
        page.getStyleClass().add("page");
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        return scroll;
    }

    private GridPane productGrid(E314115_Order order) {
        GridPane grid = new GridPane();
        grid.setId("invoiceProducts");
        grid.setHgap(14);
        grid.setVgap(4);
        grid.getStyleClass().add("bill-box");
        String[] headings = {"Product ID", "Product name", "Category", "Unit price", "Qty", "Line total"};
        for (int i = 0; i < headings.length; i++) {
            Label heading = new Label(headings[i]);
            heading.setStyle("-fx-font-weight: bold;");
            grid.add(heading, i, 0);
        }
        int row = 1;
        for (E314115_OrderLine line : order.getLines()) {
            grid.addRow(row++, new Label(line.productId()), new Label(line.productName()),
                    new Label(line.category().getDisplayName()),
                    amount(E314115_MoneyFormatter.format(line.unitPrice())),
                    amount(String.valueOf(line.quantity())),
                    amount(E314115_MoneyFormatter.format(line.lineTotal())));
        }
        for (int i = 3; i < headings.length; i++) {
            ColumnConstraints constraints = new ColumnConstraints();
            constraints.setHalignment(HPos.RIGHT);
            while (grid.getColumnConstraints().size() < i) {
                grid.getColumnConstraints().add(new ColumnConstraints());
            }
            grid.getColumnConstraints().add(constraints);
        }
        return grid;
    }

    private static Label amount(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("bill-amount");
        return label;
    }

    private static VBox pair(String caption, String value) {
        Label captionLabel = new Label(caption);
        captionLabel.getStyleClass().add("hint");
        Label valueLabel = new Label(value);
        valueLabel.setWrapText(true);
        return new VBox(0, captionLabel, valueLabel);
    }
}
