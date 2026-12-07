package com.freshmart.ui;

import com.freshmart.model.K2703093_OrderStatus;
import com.freshmart.model.K2703093_StockStatus;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.time.LocalDate;
import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Function;

/**
 * Small factory methods for the controls used on every screen, so all screens
 * look and behave the same way (consistency is one of the usability goals).
 */
public final class K2703093_UiHelper {

    /**
     * Asks the user a yes/no question. It is a replaceable function so the
     * screenshot tool can answer "yes" without a real dialog appearing.
     */
    private static BiPredicate<String, String> confirmer = K2703093_UiHelper::showConfirmDialog;

    private K2703093_UiHelper() {
    }

    /** Label used for inline success/error feedback under a form. */
    public static Label createStatusLabel(String id) {
        Label label = new Label();
        label.setId(id);
        label.setWrapText(true);
        label.getStyleClass().add("status");
        label.setManaged(false);
        label.setVisible(false);
        return label;
    }

    public static void showError(Label statusLabel, String message) {
        showStatus(statusLabel, message, "status-error");
    }

    public static void showSuccess(Label statusLabel, String message) {
        showStatus(statusLabel, message, "status-success");
    }

    public static void showInfo(Label statusLabel, String message) {
        showStatus(statusLabel, message, "status-info");
    }

    public static void clearStatus(Label statusLabel) {
        statusLabel.setText("");
        statusLabel.setVisible(false);
        statusLabel.setManaged(false);
    }

    private static void showStatus(Label statusLabel, String message, String styleClass) {
        statusLabel.getStyleClass().removeAll("status-error", "status-success", "status-info");
        statusLabel.getStyleClass().add(styleClass);
        statusLabel.setText(message);
        statusLabel.setVisible(true);
        statusLabel.setManaged(true);
    }

    public static Button primaryButton(String text, String id) {
        return button(text, id, "button-primary");
    }

    public static Button secondaryButton(String text, String id) {
        return button(text, id, "button-secondary");
    }

    public static Button dangerButton(String text, String id) {
        return button(text, id, "button-danger");
    }

    private static Button button(String text, String id, String styleClass) {
        Button button = new Button(text);
        button.setId(id);
        button.getStyleClass().add(styleClass);
        return button;
    }

    public static Label pageTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("page-title");
        return label;
    }

    public static Label sectionTitle(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-title");
        return label;
    }

    public static Label hint(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("hint");
        label.setWrapText(true);
        return label;
    }

    /** Two-column form: labels on the left, inputs stretching on the right. */
    public static GridPane formGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(4, 0, 4, 0));
        ColumnConstraints labelColumn = new ColumnConstraints();
        labelColumn.setMinWidth(120);
        ColumnConstraints inputColumn = new ColumnConstraints();
        inputColumn.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labelColumn, inputColumn);
        return grid;
    }

    /** Read-only text column built from any getter, e.g. column("ID", Product::getProductId, 80). */
    public static <T> TableColumn<T, String> column(String title, Function<T, String> valueGetter, double width) {
        TableColumn<T, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new SimpleStringProperty(valueGetter.apply(cell.getValue())));
        column.setPrefWidth(width);
        return column;
    }

    /** Status column with a coloured badge, so stock problems stand out at a glance. */
    public static <T> TableColumn<T, String> stockStatusColumn(Function<T, K2703093_StockStatus> getter, double width) {
        TableColumn<T, String> column = column("Stock status", item -> getter.apply(item).getDisplayName(), width);
        column.setCellFactory(unused -> new TableCell<>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                getStyleClass().removeAll("stock-in", "stock-low", "stock-out");
                setText(empty ? null : value);
                if (!empty && value != null) {
                    getStyleClass().add(value.startsWith("In") ? "stock-in"
                            : value.startsWith("Low") ? "stock-low" : "stock-out");
                }
            }
        });
        return column;
    }

    /** Order status column, coloured by stage. */
    public static <T> TableColumn<T, String> orderStatusColumn(Function<T, K2703093_OrderStatus> getter, double width) {
        TableColumn<T, String> column = column("Status", item -> getter.apply(item).getDisplayName(), width);
        column.setCellFactory(unused -> new TableCell<>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                getStyleClass().removeAll("order-open", "order-moving", "order-done", "order-cancelled");
                setText(empty ? null : value);
                if (!empty && value != null) {
                    getStyleClass().add(switch (value) {
                        case "Placed", "Packed" -> "order-open";
                        case "Out for Delivery" -> "order-moving";
                        case "Delivered" -> "order-done";
                        default -> "order-cancelled";
                    });
                }
            }
        });
        return column;
    }

    /**
     * Greys out dates the customer may not choose (today, the past, and more
     * than two weeks ahead). This prevents the same-day delivery error before
     * it can happen, which is friendlier than only reporting it afterwards.
     */
    public static void restrictDates(DatePicker picker, LocalDate earliest, LocalDate latest) {
        picker.setDayCellFactory(unused -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                boolean blocked = empty || date.isBefore(earliest) || date.isAfter(latest);
                setDisable(blocked);
                getStyleClass().remove("blocked-date"); // cells are reused while scrolling months
                if (blocked && !empty) {
                    getStyleClass().add("blocked-date");
                }
            }
        });
    }

    /** Yes/No question; returns true only if the user agreed. */
    public static boolean confirm(String title, String message) {
        return confirmer.test(title, message);
    }

    /** Used by the screenshot tool to answer confirmation questions automatically. */
    public static void setConfirmer(BiPredicate<String, String> newConfirmer) {
        confirmer = newConfirmer;
    }

    private static boolean showConfirmDialog(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.getDialogPane().getStylesheets().add(K2703093_FreshMartApp.stylesheet());
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && answer.get() == ButtonType.YES;
    }
}
