package com.freshmart.ui;

import com.freshmart.builder.K2703093_OrderBuilder;
import com.freshmart.exception.K2703093_FreshMartException;
import com.freshmart.exception.K2703093_OrderValidationException;
import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_DeliveryTimeSlot;
import com.freshmart.model.K2703093_Order;
import com.freshmart.model.K2703093_Product;
import com.freshmart.service.K2703093_AppContext;
import com.freshmart.util.K2703093_MoneyFormatter;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Customer: browse products by category, search by name or product ID, and
 * place a delivery order.
 *
 * The cart on the right is backed directly by an order builder. Every click
 * (add a product, pick a date, pick a time slot) is one builder step, the
 * live checklist under the cart is the builder's own validation, and "Place
 * order" is the builder's build() step.
 */
public class K2703093_ShopPane extends K2703093_DashboardPane {

    /** One row of the cart table. */
    record K2703093_CartRow(K2703093_Product product, int quantity) {
    }

    private final K2703093_Customer customer;
    private K2703093_OrderBuilder cart;

    private final ToggleGroup categoryGroup = new ToggleGroup();
    private final TextField searchField = new TextField();
    private final TableView<K2703093_Product> productTable = new TableView<>();
    private final Spinner<Integer> quantitySpinner = new Spinner<>(1, 1, 1);
    private final Button addButton = K2703093_UiHelper.primaryButton("Add to cart", "addToCartButton");
    private final Label browseStatus = K2703093_UiHelper.createStatusLabel("browseStatus");

    private final TableView<K2703093_CartRow> cartTable = new TableView<>();
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<K2703093_DeliveryTimeSlot> slotBox = new ComboBox<>();
    private final VBox billHolder = new VBox();
    private final VBox checklist = new VBox(2);
    private final Label orderStatus = K2703093_UiHelper.createStatusLabel("orderStatus");
    private final Button viewInvoiceButton = K2703093_UiHelper.secondaryButton("View invoice", "viewNewInvoiceButton");
    private K2703093_Order lastPlacedOrder;

    public K2703093_ShopPane(K2703093_AppContext context, K2703093_Customer customer) {
        super(context);
        this.customer = customer;
        this.cart = context.getOrderService().newOrderBuilder(customer);
    }

    @Override
    public String getTitle() {
        return "Shop";
    }

    @Override
    protected Node build() {
        HBox page = new HBox(14, buildBrowseCard(), buildCartCard());
        page.getStyleClass().add("page");
        return page;
    }

    // ------------------------------------------------------------------ browsing and searching

    private Node buildBrowseCard() {
        FlowPane categoryButtons = new FlowPane(6, 6);
        ToggleButton all = categoryButton("All", null, "categoryAll");
        categoryButtons.getChildren().add(all);
        for (K2703093_Category category : K2703093_Category.values()) {
            categoryButtons.getChildren().add(categoryButton(category.getDisplayName(), category,
                    "category" + category.name()));
        }
        categoryGroup.selectToggle(all);
        categoryGroup.selectedToggleProperty().addListener((obs, old, toggle) -> {
            if (toggle == null) {
                old.setSelected(true);
            } else {
                refresh();
            }
        });

        searchField.setId("productSearchField");
        searchField.setPromptText("Search by product name or ID, e.g. milk or DAI001");
        Button searchButton = K2703093_UiHelper.secondaryButton("Search", "productSearchButton");
        Button clearSearch = K2703093_UiHelper.secondaryButton("Clear", "clearSearchButton");
        searchButton.setOnAction(event -> refresh());
        searchField.setOnAction(event -> refresh());
        clearSearch.setOnAction(event -> {
            searchField.clear();
            refresh();
        });
        HBox searchRow = new HBox(8, searchField, searchButton, clearSearch);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        productTable.setId("shopProductTable");
        productTable.getColumns().add(K2703093_UiHelper.column("ID", K2703093_Product::getProductId, 70));
        productTable.getColumns().add(K2703093_UiHelper.column("Product", K2703093_Product::getProductName, 190));
        productTable.getColumns().add(K2703093_UiHelper.column("Category", p -> p.getCategory().getDisplayName(), 130));
        productTable.getColumns().add(K2703093_UiHelper.column("Unit price",
                p -> K2703093_MoneyFormatter.format(p.getUnitPrice()), 95));
        productTable.getColumns().add(K2703093_UiHelper.stockStatusColumn(K2703093_Product::getStockStatus, 95));
        productTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        productTable.setPlaceholder(new Label("No products match your search."));
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, old, product) -> onProductSelected(product));
        VBox.setVgrow(productTable, Priority.ALWAYS);

        quantitySpinner.setId("quantitySpinner");
        quantitySpinner.setEditable(true);
        quantitySpinner.setPrefWidth(80);
        addButton.setOnAction(event -> addToCart());
        HBox addRow = new HBox(8, new Label("Quantity"), quantitySpinner, addButton);
        addRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = new VBox(K2703093_UiHelper.sectionTitle("Browse products"), categoryButtons, searchRow,
                productTable, addRow,
                K2703093_UiHelper.hint("Only In Stock products can be ordered. Low Stock and Out of Stock "
                        + "items are shown so you know they exist, but they cannot be added."),
                browseStatus);
        card.getStyleClass().add("card");
        HBox.setHgrow(card, Priority.ALWAYS);
        onProductSelected(null);
        return card;
    }

    private ToggleButton categoryButton(String text, K2703093_Category category, String id) {
        ToggleButton button = new ToggleButton(text);
        button.setId(id);
        button.setUserData(category);
        button.setToggleGroup(categoryGroup);
        return button;
    }

    private void onProductSelected(K2703093_Product product) {
        boolean orderable = product != null && product.isOrderable();
        addButton.setDisable(!orderable);
        int max = orderable ? product.getStockQuantity() : 1;
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, max, 1));
        if (product != null && !orderable) {
            K2703093_UiHelper.showInfo(browseStatus, product.getProductName() + " is " + product.getStockStatus()
                    + " at the moment, so it cannot be ordered.");
        } else {
            K2703093_UiHelper.clearStatus(browseStatus);
        }
    }

    private void addToCart() {
        K2703093_Product product = productTable.getSelectionModel().getSelectedItem();
        try {
            int quantity = quantitySpinner.getValue();
            cart.addProduct(product, quantity); // builder step: products and quantities
            K2703093_UiHelper.showSuccess(browseStatus, quantity + " x " + product.getProductName() + " added to your cart.");
            refreshCart();
        } catch (K2703093_FreshMartException e) {
            K2703093_UiHelper.showError(browseStatus, e.getMessage());
        }
    }

    // ------------------------------------------------------------------ cart and checkout

    private Node buildCartCard() {
        cartTable.setId("cartTable");
        cartTable.getColumns().add(K2703093_UiHelper.column("Product", r -> r.product().getProductName(), 170));
        cartTable.getColumns().add(K2703093_UiHelper.column("Qty", r -> String.valueOf(r.quantity()), 45));
        cartTable.getColumns().add(K2703093_UiHelper.column("Line total", r -> K2703093_MoneyFormatter.format(
                r.product().getUnitPrice().multiply(java.math.BigDecimal.valueOf(r.quantity()))), 110));
        cartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        cartTable.setPlaceholder(new Label("Your cart is empty."));
        cartTable.setPrefHeight(150);
        Button removeButton = K2703093_UiHelper.secondaryButton("Remove item", "removeCartItemButton");
        removeButton.setOnAction(event -> {
            K2703093_CartRow row = cartTable.getSelectionModel().getSelectedItem();
            if (row != null) {
                cart.removeProduct(row.product());
                refreshCart();
            }
        });

        LocalDate today = LocalDate.now(context.getClock());
        datePicker.setId("deliveryDatePicker");
        datePicker.setPromptText("Choose a date");
        datePicker.setMaxWidth(Double.MAX_VALUE);
        K2703093_UiHelper.restrictDates(datePicker, today.plusDays(1), today.plusDays(K2703093_OrderBuilder.MAX_DAYS_AHEAD));
        datePicker.valueProperty().addListener((obs, old, date) -> {
            cart.deliverOn(date); // builder step: delivery date
            refreshCart();
        });
        slotBox.setId("timeSlotBox");
        slotBox.setPromptText("Choose a time slot");
        slotBox.setItems(FXCollections.observableArrayList(K2703093_DeliveryTimeSlot.values()));
        slotBox.setMaxWidth(Double.MAX_VALUE);
        slotBox.valueProperty().addListener((obs, old, slot) -> {
            cart.inTimeSlot(slot); // builder step: time slot
            refreshCart();
        });

        GridPane delivery = K2703093_UiHelper.formGrid();
        delivery.addRow(0, new Label("Delivery date"), datePicker);
        delivery.addRow(1, new Label("Time slot"), slotBox);

        Button placeButton = K2703093_UiHelper.primaryButton("Place order", "placeOrderButton");
        placeButton.setMaxWidth(Double.MAX_VALUE);
        placeButton.setOnAction(event -> placeOrder());
        viewInvoiceButton.setOnAction(event -> K2703093_InvoiceView.show(
                context.getBillingService().createInvoice(lastPlacedOrder), viewInvoiceButton.getScene().getWindow()));
        viewInvoiceButton.setVisible(false);
        viewInvoiceButton.setManaged(false);

        checklist.setId("orderChecklist");
        checklist.getStyleClass().add("problem-box");

        VBox card = new VBox(K2703093_UiHelper.sectionTitle("Your order"), cartTable, removeButton,
                K2703093_UiHelper.sectionTitle("Delivery"),
                K2703093_UiHelper.hint("Same-day delivery is not available: the earliest date is tomorrow."),
                delivery, billHolder, checklist, placeButton, orderStatus, viewInvoiceButton);
        card.getStyleClass().add("card");
        card.setPrefWidth(430);
        card.setMinWidth(410);
        ScrollPane scroll = new ScrollPane(card);
        scroll.setId("cartScroll");
        scroll.setFitToWidth(true);
        scroll.setMinWidth(430);
        // same colour as the page; "transparent" here would also wash out the default text colour
        scroll.setStyle("-fx-background-color: transparent; -fx-background: #f3f6f2;");
        return scroll;
    }

    private void refreshCart() {
        List<K2703093_CartRow> rows = new ArrayList<>();
        for (Map.Entry<K2703093_Product, Integer> item : cart.getItems().entrySet()) {
            rows.add(new K2703093_CartRow(item.getKey(), item.getValue()));
        }
        cartTable.setItems(FXCollections.observableArrayList(rows));

        billHolder.getChildren().clear();
        if (!cart.isEmpty()) {
            billHolder.getChildren().addAll(K2703093_UiHelper.sectionTitle("Bill"),
                    K2703093_BillView.create(context.getBillingService().previewBill(cart), false));
        }

        // the builder's own rules, shown before the customer presses "Place order"
        List<String> problems = cart.validate();
        checklist.getChildren().clear();
        if (problems.isEmpty()) {
            Label ready = new Label("Everything is ready - you can place this order.");
            ready.getStyleClass().add("problem-text");
            checklist.getChildren().add(ready);
        } else {
            Label heading = new Label("Before you can place this order:");
            heading.setStyle("-fx-font-weight: bold;");
            heading.getStyleClass().add("problem-text");
            checklist.getChildren().add(heading);
            for (String problem : problems) {
                Label line = new Label("- " + problem);
                line.setWrapText(true);
                line.getStyleClass().add("problem-text");
                checklist.getChildren().add(line);
            }
        }
    }

    private void placeOrder() {
        try {
            K2703093_Order order = context.getOrderService().placeOrder(cart); // builder's build() step
            lastPlacedOrder = order;
            K2703093_UiHelper.showSuccess(orderStatus, "Order " + order.getOrderId() + " has been placed for "
                    + order.getDeliveryDate().format(K2703093_OrderManagementPane.DATE) + ", "
                    + order.getTimeSlot() + ". Amount payable on delivery: "
                    + K2703093_MoneyFormatter.format(context.getBillingService().createBill(order).getAmount()) + ".");
            viewInvoiceButton.setVisible(true);
            viewInvoiceButton.setManaged(true);
            // start a new, empty cart for the next order
            cart = context.getOrderService().newOrderBuilder(customer);
            datePicker.setValue(null);
            slotBox.setValue(null);
            refresh();
        } catch (K2703093_OrderValidationException e) {
            K2703093_UiHelper.showError(orderStatus, e.getMessage());
        } catch (K2703093_FreshMartException e) {
            K2703093_UiHelper.showError(orderStatus, e.getMessage());
        }
    }

    @Override
    public void refresh() {
        K2703093_Category category = (K2703093_Category) categoryGroup.getSelectedToggle().getUserData();
        K2703093_Product selected = productTable.getSelectionModel().getSelectedItem();
        productTable.setItems(FXCollections.observableArrayList(
                context.getProductService().search(searchField.getText(), category)));
        productTable.refresh();
        if (selected != null && productTable.getItems().contains(selected)) {
            productTable.getSelectionModel().select(selected);
        }
        refreshCart();
    }

    /** Used by the screenshot tool to show a past order's invoice. */
    public K2703093_Order getLastPlacedOrder() {
        return lastPlacedOrder;
    }
}
