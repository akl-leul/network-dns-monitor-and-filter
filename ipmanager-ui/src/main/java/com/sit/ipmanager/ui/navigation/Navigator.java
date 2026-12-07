package com.sit.ipmanager.ui.navigation;

import com.sit.ipmanager.ui.AppBootstrap;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/** Coordinates scene and content-pane navigation across JavaFX {@link Screen} views. */
public class Navigator {

    private final Stage stage;
    private final AppBootstrap bootstrap;
    private StackPane contentHost;

    public Navigator(Stage stage, AppBootstrap bootstrap) {
        this.stage = Objects.requireNonNull(stage, "stage must not be null");
        this.bootstrap = Objects.requireNonNull(bootstrap, "bootstrap must not be null");
    }

    public void setContentHost(StackPane contentHost) {
        this.contentHost = contentHost;
    }

    public void showRoot(Screen screen) {
        Parent root = load(screen);
        Scene scene = new Scene(root, 1200, 760);
        URL css = getClass().getResource("/css/theme.css");
        if (css != null) {
            scene.getStylesheets().add(css.toExternalForm());
        }
        stage.setTitle(screen.getTitle());
        stage.setScene(scene);
        stage.show();
    }

    public void navigateTo(Screen screen) {
        if (contentHost == null) {
            showRoot(screen);
            return;
        }
        Parent view = load(screen);
        contentHost.getChildren().setAll(view);
        stage.setTitle("Network IP Monitor - " + screen.getTitle());
    }

    private Parent load(Screen screen) {
        try {
            URL resource = Objects.requireNonNull(
                    getClass().getResource(screen.getFxmlPath()),
                    "FXML not found: " + screen.getFxmlPath());
            FXMLLoader loader = new FXMLLoader(resource);
            loader.setControllerFactory(type -> bootstrap.createController(type, this));
            return loader.load();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to load screen: " + screen, ex);
        }
    }
}
