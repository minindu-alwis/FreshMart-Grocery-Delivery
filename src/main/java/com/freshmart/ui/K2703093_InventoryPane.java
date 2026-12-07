package com.freshmart.ui;

import com.freshmart.model.K2703093_Category;
import com.freshmart.model.K2703093_Product;
import com.freshmart.model.K2703093_StockStatus;
import com.freshmart.service.K2703093_AppContext;
import com.freshmart.strategy.K2703093_PricingStrategy;
import com.freshmart.util.K2703093_MoneyFormatter;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Administrator: view inventory by category. Shows a summary card for each
 * category (with its Table 1 rules read from the pricing strategy) and the
 * products of the chosen category.
 */
public class K2703093_InventoryPane extends K2703093_DashboardPane {

    private final ToggleGroup categoryGroup = new ToggleGroup();
    private final HBox summaryRow = new HBox(10);
    private final TableView<K2703093_Product> table = new TableView<>();
    private final Label tableTitle = K2703093_UiHelper.sectionTitle("");

    public K2703093_InventoryPane(K2703093_AppContext context) {
        super(context);
    }

    @Override
    public String getTitle() {
        return "Inventory by category";
    }

    @Override
    protected Node build() {
        HBox buttons = new HBox(6);
        buttons.setAlignment(Pos.CENTER_LEFT);
        for (K2703093_Category category : K2703093_Category.values()) {
            ToggleButton button = new ToggleButton(category.getDisplayName());
            button.setId("inventory" + category.name());
            button.setUserData(category);
            button.setToggleGroup(categoryGroup);
            buttons.getChildren().add(button);
        }
        categoryGroup.selectToggle(categoryGroup.getToggles().get(0));
        categoryGroup.selectedToggleProperty().addListener((obs, old, toggle) -> {
            if (toggle == null) {
                old.setSelected(true); // always keep one category selected
            } else {
                refresh();
            }
        });

        table.setId("inventoryTable");
        table.getColumns().add(K2703093_UiHelper.column("Product ID", K2703093_Product::getProductId, 90));
        table.getColumns().add(K2703093_UiHelper.column("Product name", K2703093_Product::getProductName, 260));
        table.getColumns().add(K2703093_UiHelper.column("Unit price",
                p -> K2703093_MoneyFormatter.format(p.getUnitPrice()), 110));
        table.getColumns().add(K2703093_UiHelper.column("Quantity", p -> String.valueOf(p.getStockQuantity()), 80));
        table.getColumns().add(K2703093_UiHelper.column("Stock value", p -> K2703093_MoneyFormatter.format(
                p.getUnitPrice().multiply(BigDecimal.valueOf(p.getStockQuantity()))), 130));
        table.getColumns().add(K2703093_UiHelper.stockStatusColumn(K2703093_Product::getStockStatus, 110));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox tableCard = new VBox(tableTitle, buttons, table);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        VBox page = new VBox(12, K2703093_UiHelper.sectionTitle("Stock summary by category"), summaryRow, tableCard);
        page.getStyleClass().add("page");
        return page;
    }

    @Override
    public void refresh() {
        Map<K2703093_Category, List<K2703093_Product>> inventory = context.getProductService().getInventoryByCategory();
        summaryRow.getChildren().clear();
        for (Map.Entry<K2703093_Category, List<K2703093_Product>> entry : inventory.entrySet()) {
            summaryRow.getChildren().add(summaryCard(entry.getKey(), entry.getValue()));
        }
        K2703093_Category selected = (K2703093_Category) categoryGroup.getSelectedToggle().getUserData();
        tableTitle.setText(selected.getDisplayName() + " - products");
        table.setItems(FXCollections.observableArrayList(inventory.get(selected)));
    }

    private Node summaryCard(K2703093_Category category, List<K2703093_Product> products) {
        int in = 0;
        int low = 0;
        int out = 0;
        int units = 0;
        for (K2703093_Product product : products) {
            units += product.getStockQuantity();
            if (product.getStockStatus() == K2703093_StockStatus.IN_STOCK) {
                in++;
            } else if (product.getStockStatus() == K2703093_StockStatus.LOW_STOCK) {
                low++;
            } else {
                out++;
            }
        }
        K2703093_PricingStrategy rules = context.getPricingStrategies().strategyFor(category);
        Label title = new Label(category.getDisplayName());
        title.getStyleClass().add("stat-title");
        Label value = new Label(products.size() + " products, " + units + " units");
        value.getStyleClass().add("stat-value");
        VBox card = new VBox(title, value,
                K2703093_UiHelper.hint(in + " in stock, " + low + " low, " + out + " out"),
                K2703093_UiHelper.hint("Delivery " + K2703093_MoneyFormatter.format(rules.getDeliveryFee())
                        + "  |  Min. order " + K2703093_MoneyFormatter.format(rules.getMinimumOrderValue())),
                K2703093_UiHelper.hint("Discount " + K2703093_MoneyFormatter.percent(rules.getDiscountRate())
                        + "  |  Tax " + K2703093_MoneyFormatter.percent(rules.getTaxRate())));
        card.getStyleClass().add("stat-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }
}
