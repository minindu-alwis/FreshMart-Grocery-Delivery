package com.freshmart.ui;

import com.freshmart.model.K2703093_Administrator;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.repository.K2703093_DatabaseManager;
import com.freshmart.service.K2703093_AppContext;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.time.Clock;
import java.util.Objects;

/**
 * JavaFX application class. It owns the single window and swaps the scene
 * root whenever the navigator is asked to move to another screen.
 */
public class K2703093_FreshMartApp extends Application implements K2703093_Navigator {

    private static final double WINDOW_WIDTH = 1220;
    private static final double WINDOW_HEIGHT = 780;

    private K2703093_AppContext context;
    private Stage stage;
    private Scene scene;

    @Override
    public void init() {
        context = new K2703093_AppContext(K2703093_DatabaseManager.getInstance(), Clock.systemDefaultZone(), true);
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
        return Objects.requireNonNull(K2703093_FreshMartApp.class.getResource("freshmart.css")).toExternalForm();
    }

    @Override
    public void showLogin() {
        show(new K2703093_LoginView(context, this));
    }

    @Override
    public void showRegistration() {
        show(new K2703093_RegistrationView(context, this));
    }

    @Override
    public void showAdminDashboard(K2703093_Administrator administrator) {
        show(new K2703093_AdminDashboardView(context, this, administrator));
    }

    @Override
    public void showCustomerDashboard(K2703093_Customer customer, String welcomeMessage) {
        show(new K2703093_CustomerDashboardView(context, this, customer, welcomeMessage));
    }

    /** Polymorphism: any BaseView subclass is shown the same way. */
    private void show(K2703093_BaseView view) {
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
