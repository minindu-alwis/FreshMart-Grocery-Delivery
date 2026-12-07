package com.freshmart.ui;

import com.freshmart.exception.K2703093_FreshMartException;
import com.freshmart.model.K2703093_Administrator;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.service.K2703093_AppContext;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Start screen with two clear paths: customers on the left (sign in or
 * register) and FreshMart staff on the right.
 */
public class K2703093_LoginView extends K2703093_BaseView {

    public K2703093_LoginView(K2703093_AppContext context, K2703093_Navigator navigator) {
        super(context, navigator);
    }

    @Override
    public String getTitle() {
        return "FreshMart - Welcome";
    }

    @Override
    protected Node buildContent() {
        Label title = K2703093_UiHelper.pageTitle("Welcome to FreshMart");
        Label subtitle = K2703093_UiHelper.hint("Fresh vegetables, fruits, dairy and household essentials "
                + "delivered to your door. Choose how you would like to continue.");

        HBox cards = new HBox(20, buildCustomerCard(), buildStaffCard());
        cards.setAlignment(Pos.CENTER);

        VBox page = new VBox(16, title, subtitle, cards);
        page.getStyleClass().add("page");
        page.setAlignment(Pos.TOP_CENTER);
        return page;
    }

    private Node buildCustomerCard() {
        TextField nicField = new TextField();
        nicField.setId("customerNic");
        nicField.setPromptText("e.g. 199912345678 or 991234567V");
        PasswordField passwordField = new PasswordField();
        passwordField.setId("customerPassword");
        passwordField.setPromptText("Password");
        Label status = K2703093_UiHelper.createStatusLabel("customerStatus");
        Button signIn = K2703093_UiHelper.primaryButton("Sign in", "customerLoginButton");
        signIn.setMaxWidth(Double.MAX_VALUE);
        Button register = K2703093_UiHelper.secondaryButton("Create a new customer account", "registerButton");
        register.setMaxWidth(Double.MAX_VALUE);

        signIn.setOnAction(event -> {
            try {
                K2703093_Customer customer = context.getCustomerService()
                        .login(nicField.getText(), passwordField.getText());
                navigator.showCustomerDashboard(customer, null);
            } catch (K2703093_FreshMartException e) {
                passwordField.clear();
                K2703093_UiHelper.showError(status, e.getMessage());
            }
        });
        nicField.setOnAction(event -> signIn.fire());
        passwordField.setOnAction(event -> signIn.fire());
        register.setOnAction(event -> navigator.showRegistration());

        VBox card = new VBox(K2703093_UiHelper.sectionTitle("Customers"),
                K2703093_UiHelper.hint("Sign in to shop, track your orders and download invoices."),
                new Label("NIC number"), nicField,
                new Label("Password"), passwordField,
                signIn, status,
                new Separator(),
                K2703093_UiHelper.hint("New to FreshMart?"),
                register,
                K2703093_UiHelper.hint("Demo customer: 200012345678 / customer123"));
        card.getStyleClass().add("card");
        card.setPrefWidth(340);
        return card;
    }

    private Node buildStaffCard() {
        TextField usernameField = new TextField();
        usernameField.setId("adminUsername");
        usernameField.setPromptText("Username");
        PasswordField passwordField = new PasswordField();
        passwordField.setId("adminPassword");
        passwordField.setPromptText("Password");
        Label status = K2703093_UiHelper.createStatusLabel("adminStatus");
        Button signIn = K2703093_UiHelper.primaryButton("Sign in as administrator", "adminLoginButton");
        signIn.setMaxWidth(Double.MAX_VALUE);

        signIn.setOnAction(event -> {
            try {
                K2703093_Administrator administrator = context.getAuthenticationService()
                        .login(usernameField.getText(), passwordField.getText());
                navigator.showAdminDashboard(administrator);
            } catch (K2703093_FreshMartException e) {
                passwordField.clear();
                K2703093_UiHelper.showError(status, e.getMessage());
            }
        });
        usernameField.setOnAction(event -> signIn.fire());
        passwordField.setOnAction(event -> signIn.fire());

        VBox card = new VBox(K2703093_UiHelper.sectionTitle("FreshMart staff"),
                K2703093_UiHelper.hint("Administrators manage products, stock levels and deliveries."),
                new Label("Username"), usernameField,
                new Label("Password"), passwordField,
                signIn, status,
                K2703093_UiHelper.hint("Demo administrator: admin / admin123"));
        card.getStyleClass().add("card");
        card.setPrefWidth(340);
        return card;
    }
}
