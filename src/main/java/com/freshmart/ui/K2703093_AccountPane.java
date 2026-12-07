package com.freshmart.ui;

import com.freshmart.exception.K2703093_FreshMartException;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.service.K2703093_AppContext;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Customer: maintain the account (personal details and password). */
public class K2703093_AccountPane extends K2703093_DashboardPane {

    private final K2703093_Customer customer;
    private final TextField nicField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextArea addressField = new TextArea();
    private final TextField emailField = new TextField();

    public K2703093_AccountPane(K2703093_AppContext context, K2703093_Customer customer) {
        super(context);
        this.customer = customer;
    }

    @Override
    public String getTitle() {
        return "My account";
    }

    @Override
    protected Node build() {
        nicField.setId("accountNic");
        nicField.setEditable(false);
        nicField.setDisable(true);
        nameField.setId("accountName");
        phoneField.setId("accountPhone");
        addressField.setId("accountAddress");
        addressField.setPrefRowCount(2);
        addressField.setWrapText(true);
        emailField.setId("accountEmail");

        GridPane details = K2703093_UiHelper.formGrid();
        details.addRow(0, new Label("NIC number"), nicField);
        details.addRow(1, new Label("Full name"), nameField);
        details.addRow(2, new Label("Contact number"), phoneField);
        details.addRow(3, new Label("Delivery address"), addressField);
        details.addRow(4, new Label("Email address"), emailField);
        Label detailStatus = K2703093_UiHelper.createStatusLabel("accountStatus");
        Button save = K2703093_UiHelper.primaryButton("Save changes", "saveAccountButton");
        save.setOnAction(event -> {
            try {
                context.getCustomerService().updateDetails(customer, nameField.getText(), phoneField.getText(),
                        addressField.getText(), emailField.getText());
                refresh();
                K2703093_UiHelper.showSuccess(detailStatus, "Your details have been saved. New orders will be "
                        + "delivered to the address above.");
            } catch (K2703093_FreshMartException e) {
                K2703093_UiHelper.showError(detailStatus, e.getMessage());
            }
        });
        VBox detailCard = new VBox(K2703093_UiHelper.sectionTitle("Personal details"),
                K2703093_UiHelper.hint("Your NIC identifies your account and cannot be changed."),
                details, save, detailStatus);
        detailCard.getStyleClass().add("card");
        HBox.setHgrow(detailCard, Priority.ALWAYS);

        PasswordField current = new PasswordField();
        current.setId("currentPassword");
        PasswordField newPassword = new PasswordField();
        newPassword.setId("newPassword");
        PasswordField confirm = new PasswordField();
        confirm.setId("confirmNewPassword");
        GridPane passwordGrid = K2703093_UiHelper.formGrid();
        passwordGrid.addRow(0, new Label("Current password"), current);
        passwordGrid.addRow(1, new Label("New password"), newPassword);
        passwordGrid.addRow(2, new Label("Confirm new"), confirm);
        Label passwordStatus = K2703093_UiHelper.createStatusLabel("passwordStatus");
        Button change = K2703093_UiHelper.secondaryButton("Change password", "changePasswordButton");
        change.setOnAction(event -> {
            try {
                context.getCustomerService().changePassword(customer, current.getText(), newPassword.getText(),
                        confirm.getText());
                K2703093_UiHelper.showSuccess(passwordStatus, "Your password has been changed.");
            } catch (K2703093_FreshMartException e) {
                K2703093_UiHelper.showError(passwordStatus, e.getMessage());
            } finally {
                current.clear();
                newPassword.clear();
                confirm.clear();
            }
        });
        VBox passwordCard = new VBox(K2703093_UiHelper.sectionTitle("Password"), passwordGrid, change, passwordStatus);
        passwordCard.getStyleClass().add("card");
        passwordCard.setPrefWidth(380);

        HBox page = new HBox(14, detailCard, passwordCard);
        page.getStyleClass().add("page");
        return page;
    }

    @Override
    public void refresh() {
        nicField.setText(customer.getNic());
        nameField.setText(customer.getFullName());
        phoneField.setText(customer.getContactNumber());
        addressField.setText(customer.getDeliveryAddress());
        emailField.setText(customer.getEmailAddress());
    }
}
