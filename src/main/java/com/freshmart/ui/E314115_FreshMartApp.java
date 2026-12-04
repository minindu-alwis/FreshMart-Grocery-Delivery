package com.freshmart.ui;

import com.freshmart.model.E314115_Administrator;
import com.freshmart.model.E314115_Customer;
import com.freshmart.repository.E314115_DatabaseManager;
import com.freshmart.service.E314115_AppContext;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.time.Clock;
import java.util.Objects;

/**
 * JavaFX application class. It owns the single window and swaps the scene
 * root whenever the navigator is asked to move to another screen.
 */
public class E314115_FreshMartApp extends Application implements E314115_Navigator {

    private static final double WINDOW_WIDTH = 1220;
    private static final double WINDOW_HEIGHT = 780;

    private E314115_AppContext context;
    private Stage stage;
    private Scene scene;

    @Override
    public void init() {
        context = new E314115_AppContext(E314115_DatabaseManager.getInstance(), Clock.systemDefaultZone(), true);
    }

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        stage.setMinWidth(1050);
        stage.setMinHeight(680);
        showLogin();
        stage.show();
    }

    @Override
    public void stop() {
        context.shutdown();
    }

    /** Location of the shared stylesheet, used by every scene and dialog. */
    public static String stylesheet() {
        return Objects.requireNonNull(E314115_FreshMartApp.class.getResource("freshmart.css")).toExternalForm();
    }

    @Override
    public void showLogin() {
        show(new E314115_LoginView(context, this));
    }

    @Override
    public void showRegistration() {
        show(new E314115_RegistrationView(context, this));
    }

    @Override
    public void showAdminDashboard(E314115_Administrator administrator) {
        show(new E314115_AdminDashboardView(context, this, administrator));
    }

    @Override
    public void showCustomerDashboard(E314115_Customer customer, String welcomeMessage) {
        show(new E314115_CustomerDashboardView(context, this, customer, welcomeMessage));
    }

    /** Polymorphism: any BaseView subclass is shown the same way. */
    private void show(E314115_BaseView view) {
        if (scene == null) {
            scene = new Scene(view.createRoot(), WINDOW_WIDTH, WINDOW_HEIGHT);
            scene.getStylesheets().add(stylesheet());
            stage.setScene(scene);
        } else {
            scene.setRoot(view.createRoot());
        }
        stage.setTitle(view.getTitle());
    }
}
