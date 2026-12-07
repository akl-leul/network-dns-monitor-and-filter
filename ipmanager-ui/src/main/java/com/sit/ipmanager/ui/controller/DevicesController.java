package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.application.inventory.InventoryService;
import com.sit.ipmanager.ui.viewmodel.DeviceRow;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;

/** Controller for the live discovered devices screen. */
public class DevicesController {

    private final InventoryService inventoryService;

    @FXML private TableView<DeviceRow> devicesTable;

    public DevicesController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @FXML
    public void initialize() {
        refresh();
    }

    @FXML
    public void refresh() {
        devicesTable.setItems(FXCollections.observableArrayList(
                inventoryService.getActiveDevices().stream().map(DeviceRow::from).toList()));
    }
}
