package com.freshmart.ui;

import com.freshmart.service.E314115_AppContext;
import javafx.scene.Node;

/**
 * One tab of a dashboard. Each tab builds its own content and knows how to
 * reload its data; the dashboard calls {@link #refresh()} whenever the tab is
 * opened, so a change made in one tab (e.g. placing an order) is always visible
 * in another (e.g. order history) without the dashboard knowing the details.
 */
public abstract class E314115_DashboardPane {

    protected final E314115_AppContext context;
    private Node content;

    protected E314115_DashboardPane(E314115_AppContext context) {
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
