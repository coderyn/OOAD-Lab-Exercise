package com.ooadlabexercise.boundary;

import javafx.scene.Scene;

/** Loads the shared JavaFX stylesheet used by all ITMS screens. */
public final class UiTheme {
    private UiTheme() {
    }

    public static void apply(Scene scene) {
        if (scene == null) {
            throw new IllegalArgumentException("Scene is required.");
        }

        java.net.URL stylesheet = UiTheme.class.getResource("/styles/itms-theme.css");
        if (stylesheet == null) {
            throw new IllegalStateException("Unable to find /styles/itms-theme.css on the classpath.");
        }
        scene.getStylesheets().add(stylesheet.toExternalForm());
    }
}
