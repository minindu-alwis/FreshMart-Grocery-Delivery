package com.freshmart.ui;

import com.freshmart.exception.K2703093_FreshMartException;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.service.K2703093_AppContext;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Customer registration with the five details required by the case study. */
public class K2703093_RegistrationView extends K2703093_BaseView {

    public K2703093_RegistrationView(K2703093_AppContext context, K2703093_Navigator navigator) {
        super(context, navigator);
    }

    @Override
    public String getTitle() {
        return "FreshMart - Register";
    }

    @Override
    protected Node buildContent() {
        TextField nicField = field("regNic", "e.g. 199912345678 or 991234567V");
        TextField nameField = field("regName", "As on your NIC");
        TextField phoneField = field("regPhone", "e.g. 0771234567");
        TextArea addressField = new TextArea();
        addressField.setId("regAddress");
        addressField.setPromptText("House number, street, city");
        addressField.setPrefRowCount(2);
        addressField.setWrapText(true);
        TextField emailField = field("regEmail", "e.g. name@gmail.com");
        PasswordField passwordField = new PasswordField();
        passwordField.setId("regPassword");
        passwordField.setPromptText("At least 6 characters");
        PasswordField confirmField = new PasswordField();
        confirmField.setId("regConfirm");
        confirmField.setPromptText("Type the password again");

        GridPane form = K2703093_UiHelper.formGrid();
        form.addRow(0, new Label("NIC number *"), nicField);
        form.addRow(1, new Label("Full name *"), nameField);
        form.addRow(2, new Label("Contact number *"), phoneField);
        form.addRow(3, new Label("Delivery address *"), addressField);
        form.addRow(4, new Label("Email address *"), emailField);
        form.addRow(5, new Label("Password *"), passwordField);
        form.addRow(6, new Label("Confirm password *"), confirmField);

        Label status = K2703093_UiHelper.createStatusLabel("regStatus");
        Button submit = K2703093_UiHelper.primaryButton("Register", "regSubmit");
        Button back = K2703093_UiHelper.secondaryButton("Back to sign in", "regBack");
        back.setOnAction(event -> navigator.showLogin());

        submit.setOnAction(event -> {
            try {
                K2703093_Customer customer = context.getCustomerService().register(nicField.getText(),
                        nameField.getText(), phoneField.getText(), addressField.getText(), emailField.getText(),
                        passwordField.getText(), confirmField.getText());
                navigator.showCustomerDashboard(customer, "Welcome to FreshMart, " + customer.getFullName()
                        + "! Your account has been created. Start shopping below.");
            } catch (K2703093_FreshMartException e) {
                K2703093_UiHelper.showError(status, e.getMessage());
            }
        });

        VBox card = new VBox(K2703093_UiHelper.sectionTitle("Create your FreshMart account"),
                K2703093_UiHelper.hint("All fields marked * are required. Your NIC identifies your account and "
                        + "cannot be changed later; every other detail can be updated from \"My account\"."),
                form, status, new HBox(10, submit, back));
        card.getStyleClass().add("card");
        card.setMaxWidth(620);

        VBox page = new VBox(16, K2703093_UiHelper.pageTitle("Customer registration"), card);
        page.getStyleClass().add("page");
        page.setAlignment(Pos.TOP_CENTER);
        return page;
    }

    private static TextField field(String id, String prompt) {
        TextField field = new TextField();
        field.setId(id);
        field.setPromptText(prompt);
        return field;
    }
}
