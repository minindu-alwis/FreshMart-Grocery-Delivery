package com.freshmart.ui;

import com.freshmart.model.E314115_Category;
import com.freshmart.model.E314115_Product;
import com.freshmart.model.E314115_StockStatus;
import com.freshmart.service.E314115_AppContext;
import com.freshmart.strategy.E314115_PricingStrategy;
import com.freshmart.util.E314115_MoneyFormatter;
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
public class E314115_InventoryPane extends E314115_DashboardPane {

    private final ToggleGroup categoryGroup = new ToggleGroup();
    private final HBox summaryRow = new HBox(10);
    private final TableView<E314115_Product> table = new TableView<>();
    private final Label tableTitle = E314115_UiHelper.sectionTitle("");

    public E314115_InventoryPane(E314115_AppContext context) {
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
        for (E314115_Category category : E314115_Category.values()) {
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
        table.getColumns().add(E314115_UiHelper.column("Product ID", E314115_Product::getProductId, 90));
        table.getColumns().add(E314115_UiHelper.column("Product name", E314115_Product::getProductName, 260));
        table.getColumns().add(E314115_UiHelper.column("Unit price",
                p -> E314115_MoneyFormatter.format(p.getUnitPrice()), 110));
        table.getColumns().add(E314115_UiHelper.column("Quantity", p -> String.valueOf(p.getStockQuantity()), 80));
        table.getColumns().add(E314115_UiHelper.column("Stock value", p -> E314115_MoneyFormatter.format(
                p.getUnitPrice().multiply(BigDecimal.valueOf(p.getStockQuantity()))), 130));
        table.getColumns().add(E314115_UiHelper.stockStatusColumn(E314115_Product::getStockStatus, 110));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox tableCard = new VBox(tableTitle, buttons, table);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        VBox page = new VBox(12, E314115_UiHelper.sectionTitle("Stock summary by category"), summaryRow, tableCard);
        page.getStyleClass().add("page");
        return page;
    }

    @Override
    public void refresh() {
        Map<E314115_Category, List<E314115_Product>> inventory = context.getProductService().getInventoryByCategory();
        summaryRow.getChildren().clear();
        for (Map.Entry<E314115_Category, List<E314115_Product>> entry : inventory.entrySet()) {
            summaryRow.getChildren().add(summaryCard(entry.getKey(), entry.getValue()));
        }
        E314115_Category selected = (E314115_Category) categoryGroup.getSelectedToggle().getUserData();
        tableTitle.setText(selected.getDisplayName() + " - products");
        table.setItems(FXCollections.observableArrayList(inventory.get(selected)));
    }

    private Node summaryCard(E314115_Category category, List<E314115_Product> products) {
        int in = 0;
        int low = 0;
        int out = 0;
        int units = 0;
        for (E314115_Product product : products) {
            units += product.getStockQuantity();
            if (product.getStockStatus() == E314115_StockStatus.IN_STOCK) {
                in++;
            } else if (product.getStockStatus() == E314115_StockStatus.LOW_STOCK) {
                low++;
            } else {
                out++;
            }
        }
        E314115_PricingStrategy rules = context.getPricingStrategies().strategyFor(category);
        Label title = new Label(category.getDisplayName());
        title.getStyleClass().add("stat-title");
        Label value = new Label(products.size() + " products, " + units + " units");
        value.getStyleClass().add("stat-value");
        VBox card = new VBox(title, value,
                E314115_UiHelper.hint(in + " in stock, " + low + " low, " + out + " out"),
                E314115_UiHelper.hint("Delivery " + E314115_MoneyFormatter.format(rules.getDeliveryFee())
                        + "  |  Min. order " + E314115_MoneyFormatter.format(rules.getMinimumOrderValue())),
                E314115_UiHelper.hint("Discount " + E314115_MoneyFormatter.percent(rules.getDiscountRate())
                        + "  |  Tax " + E314115_MoneyFormatter.percent(rules.getTaxRate())));
        card.getStyleClass().add("stat-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }
}
