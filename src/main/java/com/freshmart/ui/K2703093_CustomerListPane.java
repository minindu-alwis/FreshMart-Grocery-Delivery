package com.freshmart.ui;

import com.freshmart.model.K2703093_Customer;
import com.freshmart.service.K2703093_AppContext;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Administrator: read-only list of registered customers. */
public class K2703093_CustomerListPane extends K2703093_DashboardPane {

    private final TableView<K2703093_Customer> table = new TableView<>();

    public K2703093_CustomerListPane(K2703093_AppContext context) {
        super(context);
    }

    @Override
    public String getTitle() {
        return "Customers";
    }

    @Override
    protected Node build() {
        table.setId("customerTable");
        table.getColumns().add(K2703093_UiHelper.column("NIC", K2703093_Customer::getNic, 120));
        table.getColumns().add(K2703093_UiHelper.column("Full name", K2703093_Customer::getFullName, 170));
        table.getColumns().add(K2703093_UiHelper.column("Contact", K2703093_Customer::getContactNumber, 110));
        table.getColumns().add(K2703093_UiHelper.column("Email", K2703093_Customer::getEmailAddress, 200));
        table.getColumns().add(K2703093_UiHelper.column("Delivery address", K2703093_Customer::getDeliveryAddress, 260));
        table.getColumns().add(K2703093_UiHelper.column("Registered", c -> c.getRegisteredOn().toString(), 100));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox card = new VBox(K2703093_UiHelper.sectionTitle("Registered customers"), table);
        card.getStyleClass().add("card");
        VBox.setVgrow(card, Priority.ALWAYS);
        VBox page = new VBox(card);
        page.getStyleClass().add("page");
        return page;
    }

    @Override
    public void refresh() {
        table.setItems(FXCollections.observableArrayList(context.getCustomerService().getAllCustomers()));
    }
}
