package com.sit.ipmanager.ui.navigation;

/** Enumerates all FXML screens in the JavaFX desktop application. */
public enum Screen {
    LOGIN("/fxml/login.fxml", "Sign In"),
    MAIN_LAYOUT("/fxml/main-layout.fxml", "Network IP Monitor & DNS Filter"),
    DASHBOARD("/fxml/dashboard.fxml", "Dashboard"),
    DEVICES("/fxml/devices.fxml", "Devices"),
    INVENTORY("/fxml/inventory.fxml", "Inventory"),
    IP_POOL("/fxml/ip-pool.fxml", "IP Pool"),
    RULES("/fxml/rules.fxml", "Filter Rules"),
    LIVE_FILTER("/fxml/live-filter.fxml", "Live DNS Filter"),
    ALERTS("/fxml/alerts.fxml", "Alerts"),
    USAGE("/fxml/usage.fxml", "Usage Analytics"),
    HISTORY("/fxml/history.fxml", "Scan & Query History"),
    REPORTS("/fxml/reports.fxml", "Reports"),
    SETTINGS("/fxml/settings.fxml", "Settings"),
    AUTHORIZATION_DIALOG("/fxml/authorization-dialog.fxml", "Device Authorization");

    private final String fxmlPath;
    private final String title;

    Screen(String fxmlPath, String title) {
        this.fxmlPath = fxmlPath;
        this.title = title;
    }

    public String getFxmlPath() {
        return fxmlPath;
    }

    public String getTitle() {
        return title;
    }
}
