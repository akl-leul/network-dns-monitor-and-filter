package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.filtering.QueryLogService;
import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.core.port.AlertRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Controller for the main overview dashboard screen. */
public class DashboardController {

    private final InventoryService inventoryService;
    private final AlertRepository alertRepository;
    private final QueryLogService queryLogService;

    @FXML private Label activeDevicesLabel;
    @FXML private Label totalDevicesLabel;
    @FXML private Label openAlertsLabel;
    @FXML private Label blockedQueriesLabel;

    public DashboardController(
            InventoryService inventoryService,
            AlertRepository alertRepository,
            QueryLogService queryLogService) {
        this.inventoryService = inventoryService;
        this.alertRepository = alertRepository;
        this.queryLogService = queryLogService;
    }

    @FXML
    public void initialize() {
        refresh();
    }

    @FXML
    public void refresh() {
        activeDevicesLabel.setText(String.valueOf(inventoryService.getActiveDevices().size()));
        totalDevicesLabel.setText(String.valueOf(inventoryService.getTotalDeviceCount()));
        openAlertsLabel.setText(String.valueOf(alertRepository.findUnacknowledged().size()));
        blockedQueriesLabel.setText(String.valueOf(queryLogService.getBlockedCount()));
    }
}
