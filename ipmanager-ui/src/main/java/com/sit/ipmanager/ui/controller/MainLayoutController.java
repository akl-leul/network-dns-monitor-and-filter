package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.ui.navigation.Navigator;
import com.sit.ipmanager.ui.navigation.Screen;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;

/** Root shell controller managing sidebar navigation and active screen host. */
public class MainLayoutController {

    private final Navigator navigator;

    @FXML private StackPane contentHost;

    public MainLayoutController(Navigator navigator) {
        this.navigator = navigator;
    }

    @FXML
    public void initialize() {
        navigator.setContentHost(contentHost);
        navigator.navigateTo(Screen.DASHBOARD);
    }

    @FXML public void showDashboard() { navigator.navigateTo(Screen.DASHBOARD); }
    @FXML public void showDevices() { navigator.navigateTo(Screen.DEVICES); }
    @FXML public void showInventory() { navigator.navigateTo(Screen.INVENTORY); }
    @FXML public void showIpPool() { navigator.navigateTo(Screen.IP_POOL); }
    @FXML public void showRules() { navigator.navigateTo(Screen.RULES); }
    @FXML public void showLiveFilter() { navigator.navigateTo(Screen.LIVE_FILTER); }
    @FXML public void showAlerts() { navigator.navigateTo(Screen.ALERTS); }
    @FXML public void showUsage() { navigator.navigateTo(Screen.USAGE); }
    @FXML public void showHistory() { navigator.navigateTo(Screen.HISTORY); }
    @FXML public void showReports() { navigator.navigateTo(Screen.REPORTS); }
    @FXML public void showSettings() { navigator.navigateTo(Screen.SETTINGS); }
}
