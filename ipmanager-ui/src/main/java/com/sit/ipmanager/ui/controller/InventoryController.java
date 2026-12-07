package com.sit.ipmanager.ui.controller;

import com.sit.ipmanager.core.port.InventoryRepository;
import com.sit.ipmanager.ui.viewmodel.InventoryRow;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;

/** Controller for the registered device inventory screen. */
public class InventoryController {

    private final InventoryRepository inventoryRepository;

    @FXML private TableView<InventoryRow> inventoryTable;

    public InventoryController(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    @FXML
    public void initialize() {
        refresh();
    }

    @FXML
    public void refresh() {
        inventoryTable.setItems(FXCollections.observableArrayList(
                inventoryRepository.findAll().stream().map(InventoryRow::from).toList()));
    }
}
