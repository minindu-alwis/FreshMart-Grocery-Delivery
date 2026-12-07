package com.freshmart.tools;

import com.freshmart.model.K2703093_Administrator;
import com.freshmart.model.K2703093_Customer;
import com.freshmart.model.K2703093_DeliveryTimeSlot;
import com.freshmart.repository.K2703093_DatabaseManager;
import com.freshmart.service.K2703093_AppContext;
import com.freshmart.service.K2703093_TestClock;
import com.freshmart.ui.K2703093_AdminDashboardView;
import com.freshmart.ui.K2703093_BaseView;
import com.freshmart.ui.K2703093_CustomerDashboardView;
import com.freshmart.ui.K2703093_FreshMartApp;
import com.freshmart.ui.K2703093_InvoiceView;
import com.freshmart.ui.K2703093_LoginView;
import com.freshmart.ui.K2703093_Navigator;
import com.freshmart.ui.K2703093_RegistrationView;
import com.freshmart.ui.K2703093_UiHelper;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Report helper (not part of the delivered application): drives the real
 * screens with sample data and saves PNG screenshots for the documentation.
 * Run with: mvn exec:java -Dexec.mainClass=com.freshmart.tools.K2703093_ScreenshotTool
 *           -Dexec.classpathScope=test -Dexec.args="output-folder"
 */
public final class K2703093_ScreenshotTool implements K2703093_Navigator {

    private static final double WIDTH = 1220;
    private static final double HEIGHT = 780;
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 1);

    private final File outputFolder;
    private K2703093_TestClock clock;
    private K2703093_AppContext context;
    private Stage stage;
    private Scene scene;

    private K2703093_ScreenshotTool(File outputFolder) {
        this.outputFolder = outputFolder;
    }

    public static void main(String[] args) throws Exception {
        File folder = new File(args.length > 0 ? args[0] : "screenshots");
        folder.mkdirs();
        CountDownLatch started = new CountDownLatch(1);
        Platform.startup(started::countDown);
        started.await();
        try {
            new K2703093_ScreenshotTool(folder).run();
        } finally {
            Platform.exit();
        }
        System.exit(0);
    }

    private void run() throws Exception {
        fx(() -> {
            clock = new K2703093_TestClock(LocalDateTime.of(2026, 12, 1, 10, 0));
            context = new K2703093_AppContext(K2703093_DatabaseManager.initialise("jdbc:sqlite::memory:"), clock, true);
            K2703093_UiHelper.setConfirmer((title, message) -> true);
            stage = new Stage();
            stage.setTitle("FreshMart");
        });

        // ---------------------------------------------------------------- sign in and registration
        showLogin();
        capture("01_login");
        fx(() -> {
            this.<TextField>find("#customerNic").setText("200012345678");
            this.<PasswordField>find("#customerPassword").setText("wrongpass");
            this.<Button>find("#customerLoginButton").fire();
            this.<TextField>find("#adminUsername").setText("admin");
            this.<PasswordField>find("#adminPassword").setText("letmein");
            this.<Button>find("#adminLoginButton").fire();
        });
        capture("02_login_errors");

        showRegistration();
        fx(() -> {
            this.<TextField>find("#regNic").setText("199856701234");
            this.<TextField>find("#regName").setText("Dilini Jayasuriya");
            this.<TextField>find("#regPhone").setText("0712345678");
            this.<TextArea>find("#regAddress").setText("Kandy");
            this.<TextField>find("#regEmail").setText("dilini.j@gmail.com");
            this.<PasswordField>find("#regPassword").setText("fresh123");
            this.<PasswordField>find("#regConfirm").setText("fresh123");
            this.<Button>find("#regSubmit").fire();
        });
        capture("03_register_error");
        fx(() -> {
            this.<TextArea>find("#regAddress").setText("No. 12, Peradeniya Road, Kandy");
            this.<PasswordField>find("#regPassword").setText("fresh123");
            this.<PasswordField>find("#regConfirm").setText("fresh123");
            this.<Button>find("#regSubmit").fire();
        });
        capture("04_register_success");

        // ---------------------------------------------------------------- administrator: products and stock
        K2703093_Administrator admin = context.getAuthenticationService().login("admin", "admin123");
        showAdminDashboard(admin);
        fx(() -> selectRow(find("#productTable"), "DAI002"));
        capture("05_admin_products");
        fx(() -> {
            this.<Button>find("#clearProductButton").fire();
            this.<TextField>find("#productIdField").setText("VEG006");
            this.<TextField>find("#productNameField").setText("Cabbage (1 kg)");
            this.<ComboBox<Object>>find("#productCategoryBox").getSelectionModel().select(0);
            this.<TextField>find("#productPriceField").setText("310.00");
            this.<TextField>find("#productQuantityField").setText("75");
            this.<Button>find("#addProductButton").fire();
        });
        capture("06_admin_add_product");
        fx(() -> {
            this.<Button>find("#clearProductButton").fire();
            this.<TextField>find("#productIdField").setText("VEG001");
            this.<TextField>find("#productNameField").setText("Carrots (500 g)");
            this.<ComboBox<Object>>find("#productCategoryBox").getSelectionModel().select(0);
            this.<TextField>find("#productPriceField").setText("250");
            this.<TextField>find("#productQuantityField").setText("20");
            this.<Button>find("#addProductButton").fire();
        });
        capture("07_admin_duplicate_error");
        fx(() -> {
            selectRow(find("#productTable"), "FRU004");
            this.<TextField>find("#productQuantityField").setText("40");
            this.<ComboBox<String>>find("#productStatusBox").getSelectionModel().select(0); // automatic
            this.<Button>find("#updateStockButton").fire();
        });
        capture("08_admin_update_stock");
        fx(() -> {
            selectRow(find("#productTable"), "HH004");
            this.<TextField>find("#productQuantityField").setText("0");
            this.<ComboBox<String>>find("#productStatusBox").getSelectionModel().select(1); // In Stock
            this.<Button>find("#updateStockButton").fire();
        });
        capture("09_admin_stock_invalid");
        fx(() -> {
            selectRow(find("#productTable"), "DAI003");
            this.<TextField>find("#productNameField").setText("Cheddar Cheese (250 g)");
            this.<TextField>find("#productPriceField").setText("1490.00");
            this.<Button>find("#updateProductButton").fire();
        });
        capture("10_admin_update_product");
        fx(() -> this.<TabPane>find("#adminTabs").getSelectionModel().select(1));
        fx(() -> this.<ToggleButton>find("#inventoryDAIRY").fire());
        capture("11_admin_inventory");

        // ---------------------------------------------------------------- customer: browse, search, order
        K2703093_Customer nimal = context.getCustomerService().login("200012345678", "customer123");
        showCustomerDashboard(nimal, null);
        fx(() -> this.<ToggleButton>find("#categoryDAIRY").fire());
        capture("12_shop_browse_category");
        fx(() -> {
            this.<ToggleButton>find("#categoryAll").fire();
            this.<TextField>find("#productSearchField").setText("HH002");
            this.<Button>find("#productSearchButton").fire();
        });
        capture("13_shop_search_id");
        fx(() -> {
            this.<TextField>find("#productSearchField").setText("to");
            this.<Button>find("#productSearchButton").fire();
        });
        capture("14_shop_search_name");
        fx(() -> {
            this.<Button>find("#clearSearchButton").fire();
            selectRow(find("#shopProductTable"), "VEG004");
        });
        capture("15_shop_low_stock_blocked");
        fx(() -> {
            selectRow(find("#shopProductTable"), "VEG001");
            this.<Spinner<Integer>>find("#quantitySpinner").getValueFactory().setValue(2);
            this.<Button>find("#addToCartButton").fire();
        });
        capture("16_shop_cart_checklist");
        scrollCartToBottom();
        capture("16b_shop_cart_rules");
        fx(() -> {
            selectRow(find("#shopProductTable"), "VEG001");
            this.<Spinner<Integer>>find("#quantitySpinner").getValueFactory().setValue(8);
            this.<Button>find("#addToCartButton").fire(); // 2 + 8 = 10 carrots
            selectRow(find("#shopProductTable"), "DAI001");
            this.<Spinner<Integer>>find("#quantitySpinner").getValueFactory().setValue(10);
            this.<Button>find("#addToCartButton").fire();
            selectRow(find("#shopProductTable"), "HH002");
            this.<Spinner<Integer>>find("#quantitySpinner").getValueFactory().setValue(2);
            this.<Button>find("#addToCartButton").fire();
            this.<DatePicker>find("#deliveryDatePicker").setValue(TODAY.plusDays(2));
            this.<ComboBox<K2703093_DeliveryTimeSlot>>find("#timeSlotBox").setValue(K2703093_DeliveryTimeSlot.MORNING);
        });
        capture("17_shop_cart_ready");
        scrollCartToBottom();
        capture("17b_shop_cart_bill");
        at(10, 20);
        fx(() -> this.<Button>find("#placeOrderButton").fire());
        scrollCartToBottom();
        capture("18_order_placed");
        showInvoice("ORD00001", "19_invoice_discount");

        // a small second order (no discount) and a third one to cancel later
        at(10, 32);
        fx(() -> {
            selectRow(find("#shopProductTable"), "FRU001");
            this.<Spinner<Integer>>find("#quantitySpinner").getValueFactory().setValue(4);
            this.<Button>find("#addToCartButton").fire();
            selectRow(find("#shopProductTable"), "FRU003");
            this.<Spinner<Integer>>find("#quantitySpinner").getValueFactory().setValue(2);
            this.<Button>find("#addToCartButton").fire();
            this.<DatePicker>find("#deliveryDatePicker").setValue(TODAY.plusDays(1));
            this.<ComboBox<K2703093_DeliveryTimeSlot>>find("#timeSlotBox").setValue(K2703093_DeliveryTimeSlot.EVENING);
            this.<Button>find("#placeOrderButton").fire();
        });
        showInvoice("ORD00002", "20_invoice_no_discount");
        at(10, 41);
        fx(() -> {
            selectRow(find("#shopProductTable"), "HH003");
            this.<Spinner<Integer>>find("#quantitySpinner").getValueFactory().setValue(3);
            this.<Button>find("#addToCartButton").fire();
            this.<DatePicker>find("#deliveryDatePicker").setValue(TODAY.plusDays(4));
            this.<ComboBox<K2703093_DeliveryTimeSlot>>find("#timeSlotBox").setValue(K2703093_DeliveryTimeSlot.AFTERNOON);
            this.<Button>find("#placeOrderButton").fire();
        });

        // ---------------------------------------------------------------- administrator: order lifecycle
        showAdminDashboard(admin);
        fx(() -> this.<TabPane>find("#adminTabs").getSelectionModel().select(2));
        fx(() -> selectRow(find("#adminOrderTable"), "ORD00001"));
        capture("21_admin_orders");
        at(13, 15);
        fx(() -> this.<Button>find("#advanceOrderButton").fire());
        capture("22_admin_order_packed");

        // customer opens history while ORD00001 is Packed ...
        showCustomerDashboard(nimal, null);
        fx(() -> this.<TabPane>find("#customerTabs").getSelectionModel().select(1));
        fx(() -> selectRow(find("#historyTable"), "ORD00001"));
        capture("23_history_packed_cancellable");
        // ... the rider leaves before the customer presses Cancel, so the state refuses
        at(14, 2);
        context.getOrderService().advanceOrder("ORD00001");
        fx(() -> this.<Button>find("#cancelOrderButton").fire());
        capture("24_history_cancel_refused");
        at(14, 10);
        fx(() -> {
            selectRow(find("#historyTable"), "ORD00003");
            this.<Button>find("#cancelOrderButton").fire();
        });
        capture("25_history_cancel_success");
        showInvoice("ORD00003", "26_invoice_cancelled");

        // ---------------------------------------------------------------- administrator: deliver, remove blocked
        showAdminDashboard(admin);
        fx(() -> this.<TabPane>find("#adminTabs").getSelectionModel().select(2));
        fx(() -> selectRow(find("#adminOrderTable"), "ORD00002"));
        at(15, 0);
        fx(() -> this.<Button>find("#advanceOrderButton").fire()); // Packed
        at(15, 40);
        fx(() -> this.<Button>find("#advanceOrderButton").fire()); // Out for Delivery
        at(17, 25);
        fx(() -> this.<Button>find("#advanceOrderButton").fire()); // Delivered
        fx(() -> selectRow(find("#adminOrderTable"), "ORD00001"));
        capture("27_admin_out_for_delivery_and_emails");
        fx(() -> this.<TabPane>find("#adminTabs").getSelectionModel().select(0));
        fx(() -> {
            selectRow(find("#productTable"), "DAI001");
            this.<Button>find("#removeProductButton").fire();
        });
        capture("28_admin_remove_blocked");
        fx(() -> this.<TabPane>find("#adminTabs").getSelectionModel().select(3));
        capture("29_admin_customers");

        // ---------------------------------------------------------------- customer: notifications and account
        showCustomerDashboard(nimal, null);
        fx(() -> this.<TabPane>find("#customerTabs").getSelectionModel().select(2));
        capture("30_notifications");
        fx(() -> this.<TabPane>find("#customerTabs").getSelectionModel().select(3));
        fx(() -> {
            this.<TextField>find("#accountPhone").setText("0719876543");
            this.<TextArea>find("#accountAddress").setText("No. 40, Galle Road, Colombo 03");
            this.<Button>find("#saveAccountButton").fire();
            this.<PasswordField>find("#currentPassword").setText("wrong");
            this.<PasswordField>find("#newPassword").setText("newpass1");
            this.<PasswordField>find("#confirmNewPassword").setText("newpass1");
            this.<Button>find("#changePasswordButton").fire();
        });
        capture("31_account");
        fx(() -> this.<TabPane>find("#customerTabs").getSelectionModel().select(1));
        fx(() -> selectRow(find("#historyTable"), "ORD00002"));
        capture("32_order_history");
    }

    /** Moves the test clock on, so orders and notifications get realistic times. */
    private void at(int hour, int minute) {
        clock.setTo(TODAY.atTime(hour, minute));
    }

    private void scrollCartToBottom() throws Exception {
        Thread.sleep(400); // let the new bill be laid out first
        fx(() -> this.<ScrollPane>find("#cartScroll").setVvalue(1.0));
    }

    private void showInvoice(String orderId, String fileName) throws Exception {
        AtomicReference<Stage> holder = new AtomicReference<>();
        fx(() -> {
            Parent root = new K2703093_InvoiceView(context.getBillingService().createInvoice(
                    context.getOrderService().findOrder(orderId).orElseThrow())).createContent(() -> { });
            Stage window = new Stage();
            Scene invoiceScene = new Scene(root, 760, 860);
            invoiceScene.getStylesheets().add(K2703093_FreshMartApp.stylesheet());
            window.setScene(invoiceScene);
            window.show();
            holder.set(window);
        });
        Thread.sleep(700);
        saveSnapshot(holder.get().getScene(), fileName);
        fx(() -> holder.get().close());
    }

    // ---------------------------------------------------------------- navigator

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

    private void show(K2703093_BaseView view) {
        Runnable action = () -> {
            if (scene == null) {
                scene = new Scene(view.createRoot(), WIDTH, HEIGHT);
                scene.getStylesheets().add(K2703093_FreshMartApp.stylesheet());
                stage.setScene(scene);
                stage.show();
            } else {
                scene.setRoot(view.createRoot());
            }
            stage.setTitle(view.getTitle());
        };
        if (Platform.isFxApplicationThread()) {
            action.run();
        } else {
            try {
                fx(action);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    }

    // ---------------------------------------------------------------- helpers

    @SuppressWarnings("unchecked")
    private <T> T find(String selector) {
        Object node = scene.lookup(selector);
        if (node == null) {
            throw new IllegalStateException("Not found: " + selector);
        }
        return (T) node;
    }

    private static void selectRow(TableView<?> table, String firstColumnValue) {
        for (int i = 0; i < table.getItems().size(); i++) {
            Object cell = table.getColumns().get(0).getCellData(i);
            if (firstColumnValue.equals(cell)) {
                table.getSelectionModel().select(i);
                table.scrollTo(i);
                return;
            }
        }
        throw new IllegalStateException("Row not found: " + firstColumnValue);
    }

    private void capture(String name) throws Exception {
        Thread.sleep(600); // let layout and CSS settle
        saveSnapshot(scene, name);
    }

    private void saveSnapshot(Scene target, String name) throws Exception {
        AtomicReference<WritableImage> image = new AtomicReference<>();
        fx(() -> image.set(target.snapshot(null)));
        WritableImage fxImage = image.get();
        int width = (int) fxImage.getWidth();
        int height = (int) fxImage.getHeight();
        BufferedImage output = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        PixelReader reader = fxImage.getPixelReader();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                output.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        File file = new File(outputFolder, name + ".png");
        ImageIO.write(output, "png", file);
        System.out.println("saved " + file.getPath());
    }

    /** Runs code on the JavaFX thread and waits for it, re-throwing any error. */
    private static void fx(Runnable action) throws Exception {
        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable t) {
                failure.set(t);
            } finally {
                done.countDown();
            }
        });
        done.await();
        if (failure.get() != null) {
            throw new IllegalStateException(failure.get());
        }
    }
}
