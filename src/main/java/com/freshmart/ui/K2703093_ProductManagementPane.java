package com.freshmart.ui;

import com.freshmart.exception.K2703093_FreshMartException;
import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Product;
import com.freshmart.model.K2703093_StockStatus;
import com.freshmart.service.K2703093_AppContext;
import com.freshmart.util.K2703093_MoneyFormatter;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Administrator: add, update and remove product records, and update stock
 * quantities and stock status.
 */
public class K2703093_ProductManagementPane extends K2703093_DashboardPane {

    /** Shown in the status box; choosing it lets the system pick the status from the quantity. */
    static final String AUTOMATIC_STATUS = "Automatic (from quantity)";

    private final TableView<K2703093_Product> table = new TableView<>();
    private final ComboBox<Object> categoryFilter = new ComboBox<>();
    private final TextField searchField = new TextField();

    private final TextField idField = new TextField();
    private final TextField nameField = new TextField();
    private final ComboBox<K2703093_Category> categoryBox = new ComboBox<>();
    private final TextField priceField = new TextField();
    private final TextField quantityField = new TextField();
    private final ComboBox<String> statusBox = new ComboBox<>();
    private final Label status = K2703093_UiHelper.createStatusLabel("productStatus");

    private final Button addButton = K2703093_UiHelper.primaryButton("Add product", "addProductButton");
    private final Button updateButton = K2703093_UiHelper.secondaryButton("Update details", "updateProductButton");
    private final Button removeButton = K2703093_UiHelper.dangerButton("Remove", "removeProductButton");
    private final Button stockButton = K2703093_UiHelper.primaryButton("Update stock", "updateStockButton");

    public K2703093_ProductManagementPane(K2703093_AppContext context) {
        super(context);
    }

    @Override
    public String getTitle() {
        return "Products & stock";
    }

    @Override
    protected Node build() {
        // ---- left: product list with filter
        categoryFilter.setId("adminCategoryFilter");
        List<Object> filterItems = new ArrayList<>();
        filterItems.add("All categories");
        filterItems.addAll(List.of(K2703093_Category.values()));
        categoryFilter.setItems(FXCollections.observableArrayList(filterItems));
        categoryFilter.getSelectionModel().selectFirst();
        categoryFilter.setOnAction(event -> refresh());
        searchField.setId("adminSearchField");
        searchField.setPromptText("Search by name or product ID");
        searchField.textProperty().addListener((obs, old, text) -> refresh());

        table.setId("productTable");
        table.getColumns().add(K2703093_UiHelper.column("Product ID", K2703093_Product::getProductId, 85));
        table.getColumns().add(K2703093_UiHelper.column("Product name", K2703093_Product::getProductName, 200));
        table.getColumns().add(K2703093_UiHelper.column("Category", p -> p.getCategory().getDisplayName(), 140));
        table.getColumns().add(K2703093_UiHelper.column("Unit price",
                p -> K2703093_MoneyFormatter.format(p.getUnitPrice()), 100));
        table.getColumns().add(K2703093_UiHelper.column("Quantity", p -> String.valueOf(p.getStockQuantity()), 70));
        table.getColumns().add(K2703093_UiHelper.stockStatusColumn(K2703093_Product::getStockStatus, 105));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, product) -> fillForm(product));
        VBox.setVgrow(table, Priority.ALWAYS);

        HBox filters = new HBox(10, new Label("Category"), categoryFilter, searchField);
        filters.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);
        VBox listCard = new VBox(K2703093_UiHelper.sectionTitle("Product records"), filters, table);
        listCard.getStyleClass().add("card");
        HBox.setHgrow(listCard, Priority.ALWAYS);

        // ---- right: product form and stock form
        idField.setId("productIdField");
        idField.setPromptText("e.g. VEG006");
        nameField.setId("productNameField");
        categoryBox.setId("productCategoryBox");
        categoryBox.setItems(FXCollections.observableArrayList(K2703093_Category.values()));
        categoryBox.setMaxWidth(Double.MAX_VALUE);
        priceField.setId("productPriceField");
        priceField.setPromptText("e.g. 450.00");
        quantityField.setId("productQuantityField");
        quantityField.setPromptText("units in the store");
        statusBox.setId("productStatusBox");
        statusBox.setItems(FXCollections.observableArrayList(AUTOMATIC_STATUS, "In Stock", "Low Stock", "Out of Stock"));
        statusBox.getSelectionModel().selectFirst();
        statusBox.setMaxWidth(Double.MAX_VALUE);

        GridPane productForm = K2703093_UiHelper.formGrid();
        productForm.addRow(0, new Label("Product ID"), idField);
        productForm.addRow(1, new Label("Product name"), nameField);
        productForm.addRow(2, new Label("Category"), categoryBox);
        productForm.addRow(3, new Label("Unit price (LKR)"), priceField);

        GridPane stockForm = K2703093_UiHelper.formGrid();
        stockForm.addRow(0, new Label("Stock quantity"), quantityField);
        stockForm.addRow(1, new Label("Stock status"), statusBox);

        Button clearButton = K2703093_UiHelper.secondaryButton("Clear", "clearProductButton");
        addButton.setOnAction(event -> addProduct());
        updateButton.setOnAction(event -> updateProduct());
        removeButton.setOnAction(event -> removeProduct());
        stockButton.setOnAction(event -> updateStock());
        clearButton.setOnAction(event -> table.getSelectionModel().clearSelection());

        FlowPane productButtons = new FlowPane(8, 8, addButton, updateButton, removeButton, clearButton);
        VBox formCard = new VBox(K2703093_UiHelper.sectionTitle("Product details"), productForm,
                productButtons,
                K2703093_UiHelper.sectionTitle("Stock"),
                K2703093_UiHelper.hint("A new product uses the quantity and status below. "
                        + "Low Stock is " + K2703093_Product.LOW_STOCK_THRESHOLD + " units or fewer; "
                        + "only In Stock products can be ordered."),
                stockForm, stockButton, status);
        formCard.getStyleClass().add("card");
        formCard.setPrefWidth(430);
        formCard.setMinWidth(430);

        HBox page = new HBox(14, listCard, formCard);
        page.getStyleClass().add("page");
        fillForm(null);
        return page;
    }

    @Override
    public void refresh() {
        K2703093_Product selected = table.getSelectionModel().getSelectedItem();
        Object filter = categoryFilter.getValue();
        K2703093_Category category = filter instanceof K2703093_Category c ? c : null;
        table.setItems(FXCollections.observableArrayList(
                context.getProductService().search(searchField.getText(), category)));
        table.refresh();
        if (selected != null && table.getItems().contains(selected)) {
            table.getSelectionModel().select(selected);
        }
    }

    private void fillForm(K2703093_Product product) {
        boolean editing = product != null;
        idField.setDisable(editing); // the product ID is the key and cannot be changed
        addButton.setDisable(editing);
        updateButton.setDisable(!editing);
        removeButton.setDisable(!editing);
        stockButton.setDisable(!editing);
        if (editing) {
            idField.setText(product.getProductId());
            nameField.setText(product.getProductName());
            categoryBox.setValue(product.getCategory());
            priceField.setText(product.getUnitPrice().toPlainString());
            quantityField.setText(String.valueOf(product.getStockQuantity()));
            statusBox.setValue(product.getStockStatus().getDisplayName());
        } else {
            idField.clear();
            nameField.clear();
            categoryBox.setValue(null);
            priceField.clear();
            quantityField.clear();
            statusBox.getSelectionModel().selectFirst();
        }
    }

    private K2703093_StockStatus chosenStatus() {
        String value = statusBox.getValue();
        for (K2703093_StockStatus stockStatus : K2703093_StockStatus.values()) {
            if (stockStatus.getDisplayName().equals(value)) {
                return stockStatus;
            }
        }
        return null; // automatic
    }

    private void addProduct() {
        try {
            K2703093_Product product = context.getProductService().addProduct(idField.getText(), nameField.getText(),
                    categoryBox.getValue(), priceField.getText(), quantityField.getText(), chosenStatus());
            refresh();
            table.getSelectionModel().select(product);
            K2703093_UiHelper.showSuccess(status, product.getProductName() + " (" + product.getProductId()
                    + ") was added as " + product.getStockStatus() + ".");
        } catch (K2703093_FreshMartException e) {
            K2703093_UiHelper.showError(status, e.getMessage());
        }
    }

    private void updateProduct() {
        K2703093_Product product = table.getSelectionModel().getSelectedItem();
        try {
            context.getProductService().updateProduct(product.getProductId(), nameField.getText(),
                    categoryBox.getValue(), priceField.getText());
            refresh();
            K2703093_UiHelper.showSuccess(status, "Details of " + product.getProductId() + " were updated.");
        } catch (K2703093_FreshMartException e) {
            K2703093_UiHelper.showError(status, e.getMessage());
        }
    }

    private void updateStock() {
        K2703093_Product product = table.getSelectionModel().getSelectedItem();
        try {
            context.getProductService().updateStock(product.getProductId(), quantityField.getText(), chosenStatus());
            refresh();
            statusBox.setValue(product.getStockStatus().getDisplayName());
            K2703093_UiHelper.showSuccess(status, product.getProductId() + " now has " + product.getStockQuantity()
                    + " units and is " + product.getStockStatus() + ".");
        } catch (K2703093_FreshMartException e) {
            K2703093_UiHelper.showError(status, e.getMessage());
        }
    }

    private void removeProduct() {
        K2703093_Product product = table.getSelectionModel().getSelectedItem();
        if (!K2703093_UiHelper.confirm("Remove product", "Remove " + product + " from the catalogue?")) {
            return;
        }
        try {
            context.getProductService().removeProduct(product.getProductId());
            table.getSelectionModel().clearSelection();
            refresh();
            K2703093_UiHelper.showSuccess(status, product + " was removed.");
        } catch (K2703093_FreshMartException e) {
            K2703093_UiHelper.showError(status, e.getMessage());
        }
    }
}
