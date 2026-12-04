package com.freshmart.ui;

import com.freshmart.exception.E314115_FreshMartException;
import com.freshmart.model.E314115_Administrator;
import com.freshmart.model.E314115_Customer;
import com.freshmart.service.E314115_AppContext;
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
public class E314115_LoginView extends E314115_BaseView {

    public E314115_LoginView(E314115_AppContext context, E314115_Navigator navigator) {
        super(context, navigator);
    }

    @Override
    public String getTitle() {
        return "FreshMart - Welcome";
    }

    @Override
    protected Node buildContent() {
        Label title = E314115_UiHelper.pageTitle("Welcome to FreshMart");
        Label subtitle = E314115_UiHelper.hint("Fresh vegetables, fruits, dairy and household essentials "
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
        Label status = E314115_UiHelper.createStatusLabel("customerStatus");
        Button signIn = E314115_UiHelper.primaryButton("Sign in", "customerLoginButton");
        signIn.setMaxWidth(Double.MAX_VALUE);
        Button register = E314115_UiHelper.secondaryButton("Create a new customer account", "registerButton");
        register.setMaxWidth(Double.MAX_VALUE);

        signIn.setOnAction(event -> {
            try {
                E314115_Customer customer = context.getCustomerService()
                        .login(nicField.getText(), passwordField.getText());
                navigator.showCustomerDashboard(customer, null);
            } catch (E314115_FreshMartException e) {
                passwordField.clear();
                E314115_UiHelper.showError(status, e.getMessage());
            }
        });
        nicField.setOnAction(event -> signIn.fire());
        passwordField.setOnAction(event -> signIn.fire());
        register.setOnAction(event -> navigator.showRegistration());

        VBox card = new VBox(E314115_UiHelper.sectionTitle("Customers"),
                E314115_UiHelper.hint("Sign in to shop, track your orders and download invoices."),
                new Label("NIC number"), nicField,
                new Label("Password"), passwordField,
                signIn, status,
                new Separator(),
                E314115_UiHelper.hint("New to FreshMart?"),
                register,
                E314115_UiHelper.hint("Demo customer: 200012345678 / customer123"));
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
        Label status = E314115_UiHelper.createStatusLabel("adminStatus");
        Button signIn = E314115_UiHelper.primaryButton("Sign in as administrator", "adminLoginButton");
        signIn.setMaxWidth(Double.MAX_VALUE);

        signIn.setOnAction(event -> {
            try {
                E314115_Administrator administrator = context.getAuthenticationService()
                        .login(usernameField.getText(), passwordField.getText());
                navigator.showAdminDashboard(administrator);
            } catch (E314115_FreshMartException e) {
                passwordField.clear();
                E314115_UiHelper.showError(status, e.getMessage());
            }
        });
        usernameField.setOnAction(event -> signIn.fire());
        passwordField.setOnAction(event -> signIn.fire());

        VBox card = new VBox(E314115_UiHelper.sectionTitle("FreshMart staff"),
                E314115_UiHelper.hint("Administrators manage products, stock levels and deliveries."),
                new Label("Username"), usernameField,
                new Label("Password"), passwordField,
                signIn, status,
                E314115_UiHelper.hint("Demo administrator: admin / admin123"));
        card.getStyleClass().add("card");
        card.setPrefWidth(340);
        return card;
    }
}
