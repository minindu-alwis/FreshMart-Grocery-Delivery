package com.freshmart.ui;

import com.freshmart.decorator.E314115_Bill;
import com.freshmart.decorator.E314115_BillLine;
import com.freshmart.decorator.E314115_BillStep;
import com.freshmart.util.E314115_MoneyFormatter;
import javafx.geometry.HPos;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

/**
 * Draws a layered bill as a table of steps. Used by the live bill in the cart
 * and by the invoice, so both always show the calculation in the same way.
 */
public final class E314115_BillView {

    private E314115_BillView() {
    }

    /**
     * @param showProductDetails false in the cart (the cart table already lists
     *                           the products), true on the invoice
     */
    public static GridPane create(E314115_Bill bill, boolean showProductDetails) {
        GridPane grid = new GridPane();
        grid.setId("billGrid");
        grid.setHgap(16);
        grid.setVgap(3);
        grid.getStyleClass().add("bill-box");
        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setHgrow(Priority.ALWAYS);
        ColumnConstraints amountColumn = new ColumnConstraints();
        amountColumn.setHalignment(HPos.RIGHT);
        amountColumn.setMinWidth(120);
        grid.getColumnConstraints().addAll(labelColumn, amountColumn);

        int row = 0;
        int stepNumber = 1;
        for (E314115_BillLine line : bill.getLines()) {
            Label label = new Label(stepNumber++ + ". " + line.description());
            label.getStyleClass().add("bill-label");
            label.setWrapText(true);
            String sign = line.step() == E314115_BillStep.DISCOUNT && line.amount().signum() < 0 ? "- " : "";
            Label amount = new Label(sign + E314115_MoneyFormatter.format(line.amount().abs()));
            amount.getStyleClass().add("bill-amount");
            grid.addRow(row++, label, amount);
            if (line.step() != E314115_BillStep.PRODUCT_TOTAL || showProductDetails) {
                for (String detail : line.details()) {
                    Label detailLabel = new Label("      " + detail);
                    detailLabel.getStyleClass().add("bill-detail");
                    detailLabel.setWrapText(true);
                    grid.add(detailLabel, 0, row++, 2, 1);
                }
            }
        }
        Separator separator = new Separator();
        grid.add(separator, 0, row++, 2, 1);
        Label totalLabel = new Label("5. Final payable amount");
        totalLabel.getStyleClass().add("bill-total");
        Label total = new Label(E314115_MoneyFormatter.format(bill.getAmount()));
        total.setId("billFinalAmount");
        total.getStyleClass().addAll("bill-total", "bill-amount");
        grid.addRow(row, totalLabel, total);
        return grid;
    }
}
