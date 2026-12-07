package com.freshmart.ui;

import com.freshmart.service.K2703093_AppContext;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Template for every full screen (Template Method). It always draws the same
 * header (brand, signed-in user, log out) and leaves the body to the subclass,
 * so every screen shares one layout.
 */
public abstract class K2703093_BaseView {

    protected final K2703093_AppContext context;
    protected final K2703093_Navigator navigator;

    protected K2703093_BaseView(K2703093_AppContext context, K2703093_Navigator navigator) {
        this.context = context;
        this.navigator = navigator;
    }

    /** Window title for this screen. */
    public abstract String getTitle();

    /** The screen-specific body. */
    protected abstract Node buildContent();

    /** Text shown at the top right, e.g. the signed-in user. */
    protected String getUserCaption() {
        return "";
    }

    /** Screens shown after sign-in override this to show the log out button. */
    protected boolean isSignedIn() {
        return false;
    }

    /** Builds the complete screen: header on top, content in the middle. */
    public final Parent createRoot() {
        BorderPane root = new BorderPane();
        root.setTop(buildHeader());
        root.setCenter(buildContent());
        return root;
    }

    /**
     * Puts dashboard panes into tabs and refreshes a pane each time its tab is
     * opened. Both dashboards use it, so they behave the same way.
     */
    protected TabPane buildTabs(String id, List<K2703093_DashboardPane> panes) {
        TabPane tabs = new TabPane();
        tabs.setId(id);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        for (K2703093_DashboardPane pane : panes) {
            Tab tab = new Tab(pane.getTitle(), pane.getContent());
            tab.setOnSelectionChanged(event -> {
                if (tab.isSelected()) {
                    pane.refresh();
                }
            });
            tabs.getTabs().add(tab);
        }
        if (!panes.isEmpty()) {
            panes.get(0).refresh();
        }
        return tabs;
    }

    private Node buildHeader() {
        Label logo = new Label("FM");
        logo.getStyleClass().add("logo");
        Label brand = new Label("FreshMart");
        brand.getStyleClass().add("brand");
        Label subtitle = new Label("Grocery Delivery System");
        subtitle.getStyleClass().add("brand-subtitle");
        VBox brandText = new VBox(0, brand, subtitle);
        HBox brandBox = new HBox(10, logo, brandText);
        brandBox.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(brandBox, spacer);
        header.getStyleClass().add("app-header");
        header.setAlignment(Pos.CENTER_LEFT);

        if (isSignedIn()) {
            Label caption = new Label(getUserCaption());
            caption.getStyleClass().add("user-caption");
            Button logout = K2703093_UiHelper.secondaryButton("Log out", "logoutButton");
            logout.setOnAction(event -> navigator.showLogin());
            header.getChildren().addAll(caption, logout);
        }
        return header;
    }
}
