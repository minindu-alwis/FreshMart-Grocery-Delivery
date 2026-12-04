package com.freshmart.ui;

import javafx.application.Application;

/**
 * Program entry point.
 *
 * A separate launcher class (one that does not extend Application) lets the
 * program start from IntelliJ's normal Run button without module-path
 * settings, because the JavaFX runtime check only applies when the main class
 * itself is an Application.
 */
public final class E314115_Launcher {

    private E314115_Launcher() {
    }

    public static void main(String[] args) {
        Application.launch(E314115_FreshMartApp.class, args);
    }
}
