package com.freshmart.ui;

import com.freshmart.model.E314115_Customer;
import com.freshmart.service.E314115_AppContext;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** Administrator: read-only list of registered customers. */
public class E314115_CustomerListPane extends E314115_DashboardPane {

    private final TableView<E314115_Customer> table = new TableView<>();

    public E314115_CustomerListPane(E314115_AppContext context) {
        super(context);
    }

    @Override
    public String getTitle() {
        return "Customers";
    }

    @Override
    protected Node build() {
        table.setId("customerTable");
        table.getColumns().add(E314115_UiHelper.column("NIC", E314115_Customer::getNic, 120));
        table.getColumns().add(E314115_UiHelper.column("Full name", E314115_Customer::getFullName, 170));
        table.getColumns().add(E314115_UiHelper.column("Contact", E314115_Customer::getContactNumber, 110));
        table.getColumns().add(E314115_UiHelper.column("Email", E314115_Customer::getEmailAddress, 200));
        table.getColumns().add(E314115_UiHelper.column("Delivery address", E314115_Customer::getDeliveryAddress, 260));
        table.getColumns().add(E314115_UiHelper.column("Registered", c -> c.getRegisteredOn().toString(), 100));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox card = new VBox(E314115_UiHelper.sectionTitle("Registered customers"), table);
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
