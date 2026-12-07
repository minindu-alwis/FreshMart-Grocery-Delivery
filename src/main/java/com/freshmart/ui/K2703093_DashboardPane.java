package com.freshmart.ui;

import com.freshmart.service.K2703093_AppContext;
import javafx.scene.Node;

/**
 * One tab of a dashboard. Each tab builds its own content and knows how to
 * reload its data; the dashboard calls {@link #refresh()} whenever the tab is
 * opened, so a change made in one tab (e.g. placing an order) is always visible
 * in another (e.g. order history) without the dashboard knowing the details.
 */
public abstract class K2703093_DashboardPane {

    protected final K2703093_AppContext context;
    private Node content;

    protected K2703093_DashboardPane(K2703093_AppContext context) {
        this.context = context;
    }

    /** Tab caption. */
    public abstract String getTitle();

    protected abstract Node build();

    /** Reloads the data shown on the tab. */
    public abstract void refresh();

    /** Builds the content once and then reuses it. */
    public final Node getContent() {
        if (content == null) {
            content = build();
        }
        return content;
    }
}
