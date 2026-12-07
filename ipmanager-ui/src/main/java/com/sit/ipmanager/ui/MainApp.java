package com.sit.ipmanager.ui;

import com.sit.ipmanager.ui.navigation.Navigator;
import com.sit.ipmanager.ui.navigation.Screen;
import javafx.application.Application;
import javafx.stage.Stage;

/** JavaFX desktop entry point for Network IP Monitor & DNS Filtering System. */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        String dbPath = System.getProperty("ipmanager.db", "ipmanager.db");
        AppBootstrap bootstrap = new AppBootstrap("jdbc:sqlite:" + dbPath);
        Navigator navigator = new Navigator(primaryStage, bootstrap);
        navigator.showRoot(Screen.MAIN_LAYOUT);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
